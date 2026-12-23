package bsu.fre.java.gr7.kazushchyk.lab_Cinco.B;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class GraphicsDisplay extends JPanel {
    private Double[][] graphicsData;

    private boolean showAxis = true;
    private boolean showMarkers = true;

    // Исходные границы графика (как в лабораторной №4).
    private double minX, maxX, minY, maxY;
    private double averageY;

    // Границы и коэффициенты текущего отображения.
    private double viewMinX, viewMaxX, viewMinY, viewMaxY;
    private double scaleX, scaleY;

    // Границы выделенного участка после увеличения.
    private boolean zoomed = false;
    private double zoomMinX, zoomMaxX, zoomMinY, zoomMaxY;

    // Индекс маркера под курсором; -1 означает, что маркер не найден.
    private int selectedMarker = -1;

    // Начало выделения и прямоугольная рамка.
    private Point selectionStart;
    private Rectangle2D.Double selectionRect;

    private static final int MARGIN = 12;
    private static final int MARKER_RADIUS = 5;
    private static final int MIN_SELECTION_SIZE = 5;

    // Сохраняем штриховую линию и маркеры варианта A8 лабораторной №4.
    private final BasicStroke graphicsStroke = new BasicStroke(2.0f,
            BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10.0f,
            new float[] {16, 4, 8, 4, 8, 4, 16, 4, 4, 4}, 0.0f);
    private final BasicStroke axisStroke = new BasicStroke(2.0f);
    private final BasicStroke markerStroke = new BasicStroke(1.0f);
    private final BasicStroke selectionStroke = new BasicStroke(1.0f,
            BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f,
            new float[] {5, 5}, 0.0f);

    private final DecimalFormat formatter = new DecimalFormat(
            "0.#####", DecimalFormatSymbols.getInstance(Locale.US));

    public GraphicsDisplay() {
        setBackground(Color.WHITE);

        // Регистрируем слушателей событий мыши, как в примере лабораторной №5.
        addMouseListener(new MouseHandler());
        addMouseMotionListener(new MouseMotionHandler());
    }

    public void showGraphics(Double[][] data) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("Файл не содержит точек.");
        }

        double left = data[0][0];
        double right = data[0][0];
        double bottom = data[0][1];
        double top = data[0][1];
        double sum = 0.0;

        for (Double[] point : data) {
            left = Math.min(left, point[0]);
            right = Math.max(right, point[0]);
            bottom = Math.min(bottom, point[1]);
            top = Math.max(top, point[1]);
            sum += point[1] / data.length;
        }

        // Ненулевые диапазоны нужны для горизонтальных и вертикальных графиков.
        if (left == right) {
            double padding = Math.max(1.0, Math.abs(left) * 0.05);
            left -= padding;
            right += padding;
        }
        if (bottom == top) {
            double padding = Math.max(1.0, Math.abs(bottom) * 0.05);
            bottom -= padding;
            top += padding;
        }
        if (!Double.isFinite(right - left) || !Double.isFinite(top - bottom)) {
            throw new IllegalArgumentException("Слишком большой диапазон координат.");
        }

        graphicsData = data;
        minX = left;
        maxX = right;
        minY = bottom;
        maxY = top;
        averageY = sum;

        resetZoom();
    }

    public void setShowAxis(boolean showAxis) {
        this.showAxis = showAxis;
        repaint();
    }

    public void setShowMarkers(boolean showMarkers) {
        this.showMarkers = showMarkers;
        if (!showMarkers) {
            selectedMarker = -1;
        }
        repaint();
    }

    public boolean isHighlighted(double y) {
        return y > 2 * averageY;
    }

    // Вариант B: правая кнопка возвращает сразу к исходному масштабу.
    public void resetZoom() {
        zoomed = false;
        selectedMarker = -1;
        selectionStart = null;
        selectionRect = null;
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    private boolean updateScale() {
        double width = getWidth() - 2.0 * MARGIN;
        double height = getHeight() - 2.0 * MARGIN;
        if (graphicsData == null || width <= 0 || height <= 0) {
            return false;
        }

        if (zoomed) {
            // Выбранный прямоугольник должен занять всю рабочую область.
            viewMinX = zoomMinX;
            viewMaxX = zoomMaxX;
            viewMinY = zoomMinY;
            viewMaxY = zoomMaxY;
            scaleX = width / (viewMaxX - viewMinX);
            scaleY = height / (viewMaxY - viewMinY);
        } else {
            // Исходное отображение сохраняет пропорции, как в №4.
            double scale = Math.min(width / (maxX - minX), height / (maxY - minY));
            scaleX = scale;
            scaleY = scale;

            double extraX = (width / scale - (maxX - minX)) / 2;
            double extraY = (height / scale - (maxY - minY)) / 2;
            viewMinX = minX - extraX;
            viewMaxX = maxX + extraX;
            viewMinY = minY - extraY;
            viewMaxY = maxY + extraY;
        }

        return scaleX > 0 && scaleY > 0
                && Double.isFinite(scaleX) && Double.isFinite(scaleY)
                && Double.isFinite(viewMinX) && Double.isFinite(viewMaxX)
                && Double.isFinite(viewMinY) && Double.isFinite(viewMaxY);
    }

    // Прямое преобразование: координаты графика -> пиксели.
    protected Point2D.Double xyToPoint(double x, double y) {
        return new Point2D.Double(MARGIN + (x - viewMinX) * scaleX,
                MARGIN + (viewMaxY - y) * scaleY);
    }

    // Обратное преобразование: пиксели -> математические координаты.
    protected Point2D.Double pointToXY(double x, double y) {
        return new Point2D.Double(viewMinX + (x - MARGIN) / scaleX,
                viewMaxY - (y - MARGIN) / scaleY);
    }

    private boolean isPointVisible(Double[] point) {
        return point[0] >= viewMinX && point[0] <= viewMaxX
                && point[1] >= viewMinY && point[1] <= viewMaxY;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!updateScale()) {
            return;
        }

        Graphics2D canvas = (Graphics2D) g.create();
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (showAxis) {
            paintAxis(canvas);
        }

        // При увеличении отсекаем части линии за пределами рабочей области.
        Graphics2D graphCanvas = (Graphics2D) canvas.create();
        graphCanvas.clipRect(MARGIN, MARGIN,
                getWidth() - 2 * MARGIN + 1, getHeight() - 2 * MARGIN + 1);
        paintGraphics(graphCanvas);
        graphCanvas.dispose();

        if (showMarkers) {
            paintMarkers(canvas);
            paintLabel(canvas);
        }
        paintSelection(canvas);

        canvas.dispose();
    }

    protected void paintGraphics(Graphics2D canvas) {
        canvas.setStroke(graphicsStroke);
        canvas.setColor(Color.RED);

        GeneralPath line = new GeneralPath();
        for (int i = 0; i < graphicsData.length; i++) {
            Point2D.Double point = xyToPoint(graphicsData[i][0], graphicsData[i][1]);
            if (i == 0) {
                line.moveTo(point.x, point.y);
            } else {
                line.lineTo(point.x, point.y);
            }
        }
        canvas.draw(line);
    }

    protected void paintMarkers(Graphics2D canvas) {
        canvas.setStroke(markerStroke);

        for (Double[] point : graphicsData) {
            if (isPointVisible(point)) {
                canvas.setColor(isHighlighted(point[1]) ? Color.BLUE : Color.RED);
                paintMarker(canvas, xyToPoint(point[0], point[1]));
            }
        }
    }

    private void paintMarker(Graphics2D canvas, Point2D.Double center) {
        double x = center.x;
        double y = center.y;
        int r = MARKER_RADIUS;

        canvas.draw(new Line2D.Double(x - r, y, x + r, y));
        canvas.draw(new Line2D.Double(x, y - r, x, y + r));
        canvas.draw(new Line2D.Double(x - r, y - r, x + r, y + r));
        canvas.draw(new Line2D.Double(x - r, y + r, x + r, y - r));
    }

    // Надпись располагается рядом с ближайшим маркером и не выходит за окно.
    private void paintLabel(Graphics2D canvas) {
        if (selectedMarker < 0 || selectionStart != null) {
            return;
        }

        Double[] point = graphicsData[selectedMarker];
        if (!isPointVisible(point)) {
            return;
        }

        Point2D.Double center = xyToPoint(point[0], point[1]);
        String text = "X = " + formatter.format(point[0]) + ", Y = " + formatter.format(point[1]);

        canvas.setFont(new Font("SansSerif", Font.PLAIN, 12));
        FontMetrics metrics = canvas.getFontMetrics();
        int width = metrics.stringWidth(text) + 10;
        int height = metrics.getHeight() + 6;

        int left = (int) center.x + 8;
        int top = (int) center.y - height - 4;
        if (left + width > getWidth()) {
            left = (int) center.x - width - 8;
        }
        if (top < 0) {
            top = (int) center.y + 8;
        }
        left = Math.max(0, Math.min(left, getWidth() - width));
        top = Math.max(0, Math.min(top, getHeight() - height));

        canvas.setColor(Color.WHITE);
        canvas.fillRect(left, top, width, height);
        canvas.setColor(Color.BLACK);
        canvas.setStroke(markerStroke);
        canvas.drawRect(left, top, width, height);
        canvas.drawString(text, left + 5, top + 3 + metrics.getAscent());
    }

    private void paintSelection(Graphics2D canvas) {
        if (selectionRect != null) {
            canvas.setStroke(selectionStroke);
            canvas.setColor(Color.BLACK);
            canvas.draw(selectionRect);
        }
    }

    protected void paintAxis(Graphics2D canvas) {
        canvas.setStroke(axisStroke);
        canvas.setColor(Color.BLACK);
        canvas.setFont(new Font("Serif", Font.BOLD, 18));

        if (viewMinX <= 0 && viewMaxX >= 0) {
            Point2D.Double top = xyToPoint(0, viewMaxY);
            Point2D.Double bottom = xyToPoint(0, viewMinY);
            canvas.draw(new Line2D.Double(top, bottom));
            canvas.draw(new Line2D.Double(top.x, top.y, top.x - 5, top.y + 12));
            canvas.draw(new Line2D.Double(top.x, top.y, top.x + 5, top.y + 12));
            canvas.drawString("y", (float) top.x + 8, (float) top.y + 18);
        }

        if (viewMinY <= 0 && viewMaxY >= 0) {
            Point2D.Double left = xyToPoint(viewMinX, 0);
            Point2D.Double right = xyToPoint(viewMaxX, 0);
            canvas.draw(new Line2D.Double(left, right));
            canvas.draw(new Line2D.Double(right.x, right.y, right.x - 12, right.y - 5));
            canvas.draw(new Line2D.Double(right.x, right.y, right.x - 12, right.y + 5));
            canvas.drawString("x", (float) right.x - 20, (float) right.y - 8);
        }
    }

    // Ищем ближайший видимый маркер в пределах 7 пикселей от курсора.
    protected int findSelectedPoint(int x, int y) {
        if (!showMarkers || !updateScale()) {
            return -1;
        }

        int index = -1;
        double minDistance = 7 * 7;

        for (int i = 0; i < graphicsData.length; i++) {
            Double[] point = graphicsData[i];
            if (isPointVisible(point)) {
                Point2D.Double center = xyToPoint(point[0], point[1]);
                double distance = center.distanceSq(x, y);
                if (distance <= minDistance) {
                    minDistance = distance;
                    index = i;
                }
            }
        }
        return index;
    }

    // Не даём рамке выходить за рабочую область компонента.
    private Point limitPoint(Point point) {
        int x = Math.max(MARGIN, Math.min(point.x, getWidth() - MARGIN));
        int y = Math.max(MARGIN, Math.min(point.y, getHeight() - MARGIN));
        return new Point(x, y);
    }

    private void updateSelection(Point point) {
        Point end = limitPoint(point);
        double x = Math.min(selectionStart.x, end.x);
        double y = Math.min(selectionStart.y, end.y);
        double width = Math.abs(selectionStart.x - end.x);
        double height = Math.abs(selectionStart.y - end.y);
        selectionRect = new Rectangle2D.Double(x, y, width, height);
    }

    private void zoomToSelection() {
        if (selectionRect.width < MIN_SELECTION_SIZE
                || selectionRect.height < MIN_SELECTION_SIZE) {
            return; // Обычный щелчок или слишком маленькая рамка не меняет масштаб.
        }

        Point2D.Double topLeft = pointToXY(selectionRect.getMinX(), selectionRect.getMinY());
        Point2D.Double bottomRight = pointToXY(selectionRect.getMaxX(), selectionRect.getMaxY());

        if (bottomRight.x <= topLeft.x || topLeft.y <= bottomRight.y) {
            return;
        }

        zoomMinX = topLeft.x;
        zoomMaxX = bottomRight.x;
        zoomMinY = bottomRight.y;
        zoomMaxY = topLeft.y;
        zoomed = true;
    }

    private class MouseHandler extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent event) {
            if (SwingUtilities.isRightMouseButton(event)) {
                resetZoom();
                return;
            }

            // Вариант B предусматривает одно увеличение и возврат к исходному.
            if (!SwingUtilities.isLeftMouseButton(event) || zoomed || !updateScale()) {
                return;
            }

            if (!limitPoint(event.getPoint()).equals(event.getPoint())) {
                return;
            }

            selectionStart = event.getPoint();
            selectionRect = new Rectangle2D.Double(selectionStart.x, selectionStart.y, 0, 0);
            selectedMarker = -1;
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            repaint();
        }

        @Override
        public void mouseReleased(MouseEvent event) {
            if (!SwingUtilities.isLeftMouseButton(event) || selectionStart == null) {
                return;
            }

            updateSelection(event.getPoint());
            zoomToSelection();
            selectionStart = null;
            selectionRect = null;
            setCursor(Cursor.getDefaultCursor());

            selectedMarker = findSelectedPoint(event.getX(), event.getY());
            repaint();
        }

        @Override
        public void mouseExited(MouseEvent event) {
            selectedMarker = -1;
            repaint();
        }
    }

    private class MouseMotionHandler implements MouseMotionListener {
        @Override
        public void mouseMoved(MouseEvent event) {
            if (selectionStart == null) {
                selectedMarker = findSelectedPoint(event.getX(), event.getY());
                repaint();
            }
        }

        @Override
        public void mouseDragged(MouseEvent event) {
            if (selectionStart != null) {
                updateSelection(event.getPoint());
                repaint();
            }
        }
    }
}

