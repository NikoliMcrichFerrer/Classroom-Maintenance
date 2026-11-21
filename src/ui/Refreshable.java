package ui;

/**
 * Implement this if your panel shows data that can change elsewhere
 * (e.g. the dashboard after someone adds an issue). MainFrame calls refresh()
 * every time your panel is opened.
 */
public interface Refreshable {
    void refresh();
}