package ru.derzhava.home;

import java.util.function.Consumer;
import java.util.function.Function;

enum Launcher {
    MAX("ru.oneme.app"), VK("com.vkontakte.android"), DIAL(null),
    SBER("ru.sberbankmobile"), MKB("ru.mkb.mobile"), STORE("ru.vk.store"),
    SERVICES("ru.rostel"), OZON("ru.ozon.app.android"), YANDEX("ru.yandex.searchplugin");

    final String packageName;

    Launcher(String packageName) {
        this.packageName = packageName;
    }

    static <T> boolean open(String key, Function<Launcher, T> resolve, Consumer<T> start) {
        for (Launcher entry : values()) {
            if (!entry.name().equals(key)) continue;
            T intent = resolve.apply(entry);
            if (intent == null) return false;
            start.accept(intent);
            return true;
        }
        return false;
    }
}
