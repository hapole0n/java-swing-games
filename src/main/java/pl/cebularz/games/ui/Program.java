package pl.cebularz.games.ui;

/** What the desktop has to know about a window. Coordinates are pixels inside the window. */
public interface Program {
    String title();
    String icon();
    int width();
    int height();
    void paint(Pix p);
    default String status() { return ""; }
    /** Called sixty times a second. */
    default void step() { }
    default void press(int x, int y) { }
    default void release() { }
    default void type(char c) { }
    /** Ends what the program does by itself. Called when a person takes over from the computer and when the window is closed. */
    default void stop() { }
    /** The computer plays: called instead of a person, as often as step. */
    default void demo() { }
    /** Is there anything the computer could play? */
    default boolean plays() { return true; }
}
