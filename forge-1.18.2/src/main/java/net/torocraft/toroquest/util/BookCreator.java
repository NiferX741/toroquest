package net.torocraft.toroquest.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.torocraft.toroquest.ToroQuest;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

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
        ListTag pages = new ListTag();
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
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", title);
        tag.putString("author", author);
        tag.put("pages", pages);
        return book;
    }

    private static StringBuilder appendWords(ListTag pages, StringBuilder page, String line) {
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

    private static StringBuilder writePage(ListTag pages, StringBuilder page) {
        if (page.length() == 0) return page;
        pages.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent(page.toString()))));
        if (pages.size() >= 50) {
            throw new IndexOutOfBoundsException("out of book pages");
        }
        return new StringBuilder(256);
    }
}
