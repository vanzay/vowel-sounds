package org.astu.vowel_sounds.gui.components;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Horizontal mouse selection
 *
 * @author ivan
 */
public class HorizontalSelection extends MouseAdapter {

    private SelectionChangeListener selectionChangeListener;
    private int start;
    private int end;
    private int prevEnd;
    private int limit;

    public void setSelectionChangeListener(SelectionChangeListener selectionChangeListener) {
        this.selectionChangeListener = selectionChangeListener;
    }

    public void reset(int pos) {
        start = pos;
        end = pos;
        prevEnd = pos;
    }

    public boolean isEmpty() {
        return start == end;
    }

    public int getStart() {
        return Math.min(start, end);
    }

    public int getEnd() {
        return Math.max(start, end);
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        selectionChangeListener.selectionChanged(getStart(), getEnd()); // clear previous selection
        reset(e.getX());
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        int x = e.getX();

        if (x < 0) {
            x = 0;
        } else if (x > limit) {
            x = limit;
        }

        prevEnd = end;
        end = x;

        selectionChangeListener.selectionChanged(Math.min(prevEnd, end), Math.max(prevEnd, end));
    }
}
