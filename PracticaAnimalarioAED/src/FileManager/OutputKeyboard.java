package FileManager;
import LabMouses.*;

/**
 * Shows information on the screen: menus, mice and messages.
 * All the System.out of the user interface is here, so the main only
 * decides what to do and the model classes don't print anything.
 */
public class OutputKeyboard {

    /** Shows a message. */
    public static void showMessage(String message) {
        System.out.println(message);
    }
}