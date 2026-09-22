# CARGO EXPRESS: Node Operator

## Milestone 0

JavaFX 3D window using `SubScene`, `PerspectiveCamera`, and one rotating `Box`.

## Milestone 1

First-person camera movement is now available:

- `WASD`: move
- `Shift`: sprint
- Mouse: look around
- `ESC`: close the window

Requirements:

- JDK 21+
- Maven 3.9+

Run from this folder:

```powershell
mvn javafx:run
```

Press the normal window close button to exit. `Node.java` and `SingleLinkedList.java` are copied unchanged from the Swing project.

Mouse look uses an AWT cursor recenter fallback because JavaFX has no portable native cursor-lock API.
