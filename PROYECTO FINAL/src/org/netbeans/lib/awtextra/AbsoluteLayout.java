package org.netbeans.lib.awtextra;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager2;
import java.util.HashMap;
import java.util.Map;

/**
 * Reemplazo de la clase del mismo nombre que trae NetBeans (Swing Layout Extensions).
 * Coloca cada componente en las coordenadas que indica su {@link AbsoluteConstraints}.
 * Existe para que el proyecto compile en cualquier IDE sin agregar el jar.
 */
public class AbsoluteLayout implements LayoutManager2, java.io.Serializable {

    private final Map<Component, AbsoluteConstraints> constraints = new HashMap<Component, AbsoluteConstraints>();

    @Override
    public void addLayoutComponent(String name, Component comp) {
        throw new IllegalArgumentException();
    }

    @Override
    public void addLayoutComponent(Component comp, Object constr) {
        if (!(constr instanceof AbsoluteConstraints)) {
            throw new IllegalArgumentException();
        }
        constraints.put(comp, (AbsoluteConstraints) constr);
    }

    @Override
    public void removeLayoutComponent(Component comp) {
        constraints.remove(comp);
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        return calcular(false);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return calcular(true);
    }

    @Override
    public Dimension maximumLayoutSize(Container target) {
        return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    @Override
    public void layoutContainer(Container parent) {
        for (Map.Entry<Component, AbsoluteConstraints> e : constraints.entrySet()) {
            Component comp = e.getKey();
            AbsoluteConstraints ac = e.getValue();
            Dimension size = comp.getPreferredSize();
            int width = ac.getWidth() == -1 ? size.width : ac.getWidth();
            int height = ac.getHeight() == -1 ? size.height : ac.getHeight();
            comp.setBounds(ac.x, ac.y, width, height);
        }
    }

    @Override
    public float getLayoutAlignmentX(Container target) {
        return 0.5f;
    }

    @Override
    public float getLayoutAlignmentY(Container target) {
        return 0.5f;
    }

    @Override
    public void invalidateLayout(Container target) {
    }

    /** Tamano que necesita el contenedor para que quepa el componente mas lejano. */
    private Dimension calcular(boolean minimo) {
        int maxWidth = 0;
        int maxHeight = 0;
        for (Map.Entry<Component, AbsoluteConstraints> e : constraints.entrySet()) {
            AbsoluteConstraints ac = e.getValue();
            Dimension size = minimo ? e.getKey().getMinimumSize() : e.getKey().getPreferredSize();
            int width = ac.getWidth() == -1 ? size.width : ac.getWidth();
            int height = ac.getHeight() == -1 ? size.height : ac.getHeight();
            maxWidth = Math.max(maxWidth, ac.x + width);
            maxHeight = Math.max(maxHeight, ac.y + height);
        }
        return new Dimension(maxWidth, maxHeight);
    }
}
