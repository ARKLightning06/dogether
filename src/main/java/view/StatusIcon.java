package view;

import entity.TaskStatus;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import javax.swing.Icon;

/**
 * A small drawn icon for a task's status: an empty ring for to do, a half filled ring for
 * in progress and a filled circle with a tick for done. There is also a plain tick and a
 * pencil for menus and list titles. The icons are drawn instead of using text symbols,
 * because some fonts don't have those symbols and show empty boxes.
 */
public final class StatusIcon implements Icon {
    private static final float RING_WIDTH = 1.8f;
    private static final float TICK_WIDTH = 2f;
    private static final double HALF_START = 90;
    private static final double HALF_EXTENT = 180;
    private static final double TICK_LEFT_X = 0.28;
    private static final double TICK_LEFT_Y = 0.52;
    private static final double TICK_BOTTOM_X = 0.44;
    private static final double TICK_BOTTOM_Y = 0.68;
    private static final double TICK_RIGHT_X = 0.73;
    private static final double TICK_RIGHT_Y = 0.34;
    private static final double PLAIN_TICK_LEFT_Y = 0.55;
    private static final double PLAIN_TICK_BOTTOM_Y = 0.82;
    private static final double PLAIN_TICK_RIGHT_Y = 0.2;
    private static final double PLAIN_TICK_LEFT_X = 0.1;
    private static final double PLAIN_TICK_BOTTOM_X = 0.38;
    private static final double PLAIN_TICK_RIGHT_X = 0.9;
    private static final double PENCIL_ANGLE = -45;
    private static final double PENCIL_WIDTH = 0.3;
    private static final double PENCIL_TIP = 0.25;
    private static final double PENCIL_GAP = 0.06;
    private static final double PENCIL_ERASER = 0.14;

    /** Which picture to draw. */
    enum Shape {
        RING, HALF, FILLED_TICK, TICK, PENCIL
    }

    private final Shape shape;
    private final int size;
    private final Color colour;

    private StatusIcon(Shape shape, int size, Color colour) {
        this.shape = shape;
        this.size = size;
        this.colour = colour;
    }

    /**
     * Returns the icon for a status.
     *
     * @param status the task's status
     * @param size the width and height in pixels
     * @param colour the colour to draw in
     * @return the icon
     */
    public static StatusIcon forStatus(TaskStatus status, int size, Color colour) {
        final Shape shape;
        if (status == TaskStatus.DONE) {
            shape = Shape.FILLED_TICK;
        } else if (status == TaskStatus.IN_PROGRESS) {
            shape = Shape.HALF;
        } else {
            shape = Shape.RING;
        }
        return new StatusIcon(shape, size, colour);
    }

    /**
     * Returns a plain tick with no circle, for buttons and menus.
     *
     * @param size the width and height in pixels
     * @param colour the colour to draw in
     * @return the icon
     */
    public static StatusIcon tick(int size, Color colour) {
        return new StatusIcon(Shape.TICK, size, colour);
    }

    /**
     * Returns a small slanted pencil, shown when a list name can be clicked to rename it.
     *
     * @param size the width and height in pixels
     * @param colour the colour to draw in
     * @return the icon
     */
    public static StatusIcon pencil(int size, Color colour) {
        return new StatusIcon(Shape.PENCIL, size, colour);
    }

    /**
     * Returns which picture this icon draws.
     *
     * @return the shape
     */
    Shape getShape() {
        return shape;
    }

    /**
     * Returns the colour this icon draws in.
     *
     * @return the colour
     */
    Color getColour() {
        return colour;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        final Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(colour);
        final double inset = RING_WIDTH / 2;
        final Ellipse2D.Double circle = new Ellipse2D.Double(inset, inset, size - RING_WIDTH, size - RING_WIDTH);
        if (shape == Shape.RING) {
            g2.setStroke(new BasicStroke(RING_WIDTH));
            g2.draw(circle);
        } else if (shape == Shape.HALF) {
            g2.setStroke(new BasicStroke(RING_WIDTH));
            g2.draw(circle);
            g2.fill(new Arc2D.Double(circle.getBounds2D(), HALF_START, HALF_EXTENT, Arc2D.PIE));
        } else if (shape == Shape.FILLED_TICK) {
            g2.fill(new Ellipse2D.Double(0, 0, size, size));
            g2.setColor(Color.WHITE);
            drawTick(g2, TICK_LEFT_X, TICK_LEFT_Y, TICK_BOTTOM_X, TICK_BOTTOM_Y, TICK_RIGHT_X, TICK_RIGHT_Y);
        } else if (shape == Shape.PENCIL) {
            drawPencil(g2);
        } else {
            drawTick(g2, PLAIN_TICK_LEFT_X, PLAIN_TICK_LEFT_Y, PLAIN_TICK_BOTTOM_X, PLAIN_TICK_BOTTOM_Y,
                    PLAIN_TICK_RIGHT_X, PLAIN_TICK_RIGHT_Y);
        }
        g2.dispose();
    }

    private void drawTick(Graphics2D g2, double leftX, double leftY, double bottomX, double bottomY,
                          double rightX, double rightY) {
        g2.setStroke(new BasicStroke(TICK_WIDTH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        final Path2D.Double tick = new Path2D.Double();
        tick.moveTo(size * leftX, size * leftY);
        tick.lineTo(size * bottomX, size * bottomY);
        tick.lineTo(size * rightX, size * rightY);
        g2.draw(tick);
    }

    /** A pencil lying from bottom left to top right: a pointed tip, a body and an eraser end. */
    private void drawPencil(Graphics2D g2) {
        final Graphics2D pen = (Graphics2D) g2.create();
        pen.rotate(Math.toRadians(PENCIL_ANGLE), size / 2.0, size / 2.0);
        final double width = size * PENCIL_WIDTH;
        final double top = (size - width) / 2;
        final double tipLength = size * PENCIL_TIP;
        final Path2D.Double tip = new Path2D.Double();
        tip.moveTo(0, size / 2.0);
        tip.lineTo(tipLength, top);
        tip.lineTo(tipLength, top + width);
        tip.closePath();
        pen.fill(tip);
        final double gap = size * PENCIL_GAP;
        final double eraser = size * PENCIL_ERASER;
        pen.fill(new Rectangle2D.Double(tipLength + gap, top,
                size - tipLength - 2 * gap - eraser, width));
        pen.fill(new Rectangle2D.Double(size - eraser, top, eraser, width));
        pen.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
