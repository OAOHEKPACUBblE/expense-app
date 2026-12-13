package ru.didenko;

public enum Category {
    EDA("еда"),
    TRANSPORT("транспорт"),
    ZDOROVE("здоровье"),
    CAFE("кафе"),
    ZHILE("жильё"),
    ODEJDA("одежда"),
    OBUCHENIE("обучение"),
    SVYAZ("связь"),
    RAZVLECHENIYA("развлечения"),
    PODARKI("подарки"),
    PUTESHESTVIYA("путешествия"),
    DRUGIE("другое");

    private final String imya;

    Category(String imya) {
        this.imya = imya;
    }

    public String getImya() {
        return imya;
    }

    @Override
    public String toString() {
        return imya;
    }
}
