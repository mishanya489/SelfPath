package com.planner.selfpath.dto;

public final class DictionaryLabels {

    private DictionaryLabels() {
    }

    public static String goalStatus(String code) {
        if (code == null) return "—";
        return switch (code) {
            case "ACTIVE" -> "Активна";
            case "COMPLETED" -> "Завершена";
            case "ARCHIVED" -> "В архиве";
            default -> code;
        };
    }

    public static String frequency(String code) {
        if (code == null) return "—";
        return switch (code) {
            case "DAILY" -> "Каждый день";
            case "WEEKLY" -> "Раз в неделю";
            default -> code;
        };
    }

    public static String materialType(String code) {
        if (code == null) return "—";
        return switch (code) {
            case "COURSE" -> "Курс";
            case "BOOK" -> "Книга";
            case "ARTICLE" -> "Статья";
            case "VIDEO" -> "Видео";
            case "OTHER" -> "Другое";
            default -> code;
        };
    }

    public static String materialStatus(String code) {
        if (code == null) return "—";
        return switch (code) {
            case "PLANNED" -> "Запланировано";
            case "IN_PROGRESS" -> "В процессе";
            case "COMPLETED" -> "Завершено";
            default -> code;
        };
    }

    /** "1,3,5" -> "Пн, Ср, Пт". */
    public static String daysOfWeek(String code) {
        if (code == null || code.isBlank()) return "Каждый день";
        StringBuilder result = new StringBuilder();
        for (String part : code.split(",")) {
            String day = switch (part.trim()) {
                case "1" -> "Пн";
                case "2" -> "Вт";
                case "3" -> "Ср";
                case "4" -> "Чт";
                case "5" -> "Пт";
                case "6" -> "Сб";
                case "7" -> "Вс";
                default -> part.trim();
            };
            if (result.length() > 0) result.append(", ");
            result.append(day);
        }
        return result.toString();
    }
}
