package com.vrs.views;

/**
 * CONSOLE VIEW - MVC View layer
 * All output goes through here — controllers never use System.out directly.
 * In a web app, this would be replaced by HTTP responses / JSP / Thymeleaf.
 */
public class ConsoleView {

    public void showMessage(String msg) {
        System.out.println(msg);
    }

    public void showSuccess(String msg) {
        System.out.println("✅ " + msg);
    }

    public void showError(String msg) {
        System.out.println("❌ " + msg);
    }

    public void showSeparator() {
        System.out.println("─".repeat(60));
    }

    public void showHeader(String title) {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("  " + title);
        System.out.println("═".repeat(60));
    }

    public void showTableRow(String... cols) {
        StringBuilder sb = new StringBuilder("  │");
        for (String col : cols) sb.append(String.format(" %-20s│", col));
        System.out.println(sb);
    }
}
