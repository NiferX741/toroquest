package net.torocraft.toroquest.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.torocraft.toroquest.ToroQuest;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Builds a written book from the text files shipped with the original mod. */
public final class BookCreator {
    public enum BookTypes {
        CIV_LORE, FICTION, GAME_HINTS, LOCATION_HINTS
    }

    private BookCreator() {}

    public static ItemStack createBook(BookTypes type, String name) {
        try {
            ItemStack book = loadBook(type, name);
            if (book != null) return book;
        } catch (Exception e) {
            ToroQuest.LOG.warn("Could not load book {}/{}", type, name, e);
        }
        return new ItemStack(Items.BOOK);
    }

    private static ItemStack loadBook(BookTypes type, String name) throws Exception {
        String path = "/assets/toroquest/books/" + type.name().toLowerCase() + "/" + name + ".txt";
        InputStream stream = BookCreator.class.getResourceAsStream(path);
        if (stream == null) {
            ToroQuest.LOG.warn("Book file not found [{}]", path);
            return null;
        }
        String title = "ToroQuest";
        String author = "ToroCraft";
        List<Filterable<Component>> pages = new ArrayList<>();
        StringBuilder page = new StringBuilder(256);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (lineNumber < 4 && line.isEmpty()) {
                    lineNumber++;
                    continue;
                }
                if (lineNumber == 1) {
                    title = line;
                } else if (lineNumber == 2) {
                    author = line;
                } else if (line.isEmpty()) {
                    page = writePage(pages, page);
                } else {
                    page = appendWords(pages, page, line);
                }
                lineNumber++;
            }
            writePage(pages, page);
        } catch (IndexOutOfBoundsException e) {
            ToroQuest.LOG.warn(e.getMessage());
        }
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough(title), author, 0, pages, true));
        return book;
    }

    private static StringBuilder appendWords(List<Filterable<Component>> pages, StringBuilder page, String line) {
        String[] words = line.split("\\s+");
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (word.isEmpty()) continue;
            if (page.length() + word.length() > 255) {
                page = writePage(pages, page);
            } else if (page.length() > 0) {
                page.append(' ');
            }
            page.append(word);
        }
        return page;
    }

    private static StringBuilder writePage(List<Filterable<Component>> pages, StringBuilder page) {
        if (page.length() == 0) return page;
        pages.add(Filterable.passThrough(Component.literal(page.toString())));
        if (pages.size() >= 50) {
            throw new IndexOutOfBoundsException("out of book pages");
        }
        return new StringBuilder(256);
    }
}
