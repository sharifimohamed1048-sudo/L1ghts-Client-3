package dev.l1ghts.client.capture;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.l1ghts.client.L1ghtsClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Phase 2 (Debug): Passives Auslesen geoeffneter Container-Menues (/ah, /order, /sell ...).
 * Liest NUR, was der Server dem Client ohnehin schickt (Slots + Lore). Klickt nichts, sendet nichts.
 * Der Spieler blaettert selbst. Jede stabile Seite wird als JSON in config/l1ghts/dumps/ gespeichert.
 * UNGETESTET gegen 26.3 - bei Kompilierfehlern Namen anpassen.
 */
public final class ScreenDumper {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "l1ghts-io"); t.setDaemon(true); return t; });
    private static final int SAMPLE_EVERY_TICKS = 10;
    private static final int MAX_DUMPS_PER_SESSION = 500;

    private static int tick;
    private static String previousSample = "";
    private static String lastWritten = "";
    private static int written;

    private ScreenDumper() {}

    public static void tick(Minecraft mc) {
        if (!(mc.screen instanceof AbstractContainerScreen<?> screen) || mc.player == null || mc.level == null) {
            previousSample = ""; lastWritten = ""; tick = 0; return;
        }
        if (++tick % SAMPLE_EVERY_TICKS != 0 || written >= MAX_DUMPS_PER_SESSION) return;

        JsonObject root = snapshot(mc, screen);
        String content = GSON.toJson(root.get("slots")) + root.get("title");
        // Nur schreiben, wenn Inhalt zweimal hintereinander gleich (Seite fertig geladen) und neu.
        if (content.equals(previousSample) && !content.equals(lastWritten)) {
            lastWritten = content;
            write(root);
        }
        previousSample = content;
    }

    private static JsonObject snapshot(Minecraft mc, AbstractContainerScreen<?> screen) {
        JsonObject root = new JsonObject();
        root.addProperty("title", screen.getTitle().getString());
        root.addProperty("menuType", screen.getMenu().getClass().getSimpleName());
        root.addProperty("capturedAt", LocalDateTime.now().toString());
        JsonArray slots = new JsonArray();
        for (Slot slot : screen.getMenu().slots) {
            if (slot.container instanceof Inventory) continue; // Spielerinventar ueberspringen
            ItemStack st = slot.getItem();
            if (st.isEmpty()) continue;
            JsonObject o = new JsonObject();
            o.addProperty("slot", slot.index);
            o.addProperty("item", BuiltInRegistries.ITEM.getKey(st.getItem()).toString());
            o.addProperty("count", st.getCount());
            o.addProperty("name", st.getHoverName().getString());
            JsonArray lore = new JsonArray();
            for (Component c : st.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.Default.NORMAL)) {
                lore.add(c.getString());
            }
            o.add("tooltip", lore);
            slots.add(o);
        }
        root.add("slots", slots);
        return root;
    }

    private static void write(JsonObject root) {
        written++;
        String title = root.get("title").getAsString().replaceAll("[^A-Za-z0-9]+", "_");
        String name = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS").format(LocalDateTime.now())
                + "-" + title + ".json";
        String json = GSON.toJson(root);
        IO.execute(() -> {
            try {
                Path dir = FabricLoader.getInstance().getConfigDir().resolve("l1ghts").resolve("dumps");
                Files.createDirectories(dir);
                Files.writeString(dir.resolve(name), json, StandardCharsets.UTF_8);
                L1ghtsClient.LOG.info("Dump gespeichert: {}", name);
            } catch (Exception e) {
                L1ghtsClient.LOG.error("Dump fehlgeschlagen", e);
            }
        });
    }
}
