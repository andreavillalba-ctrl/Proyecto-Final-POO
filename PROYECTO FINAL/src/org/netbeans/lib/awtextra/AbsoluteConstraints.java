package org.netbeans.lib.awtextra;

import java.awt.Dimension;
import java.awt.Point;

/**
 * Reemplazo de la clase del mismo nombre que trae NetBeans (Swing Layout Extensions).
 * Guarda la posicion y el tamano de un componente dentro de {@link AbsoluteLayout}.
 * Existe para que el proyecto compile en cualquier IDE sin agregar el jar.
 */
public class AbsoluteConstraints implements java.io.Serializable {

    public int x;
    public int y;
    public int width = -1;
    public int height = -1;

    public AbsoluteConstraints(Point pos) {
        this(pos.x, pos.y);
    }

    public AbsoluteConstraints(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public AbsoluteConstraints(Point pos, Dimension size) {
        this.x = pos.x;
        this.y = pos.y;
        this.width = size.width;
        this.height = size.height;
    }

    public AbsoluteConstraints(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Point getPosition() {
        return new Point(x, y);
    }

    public Dimension getSize() {
        return new Dimension(width, height);
    }
}
