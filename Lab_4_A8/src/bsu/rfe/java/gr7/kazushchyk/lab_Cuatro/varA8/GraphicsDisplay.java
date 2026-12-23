package bsu.rfe.java.gr7.kazushchyk.lab_Cuatro.varA8;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import javax.swing.JPanel;

public class GraphicsDisplay extends JPanel {
    private Double[][] graphicsData;

    private boolean showAxis = true;
    private boolean showMarkers = true;

    // Исходные границы графика и среднее значение функции.
    private double minX, maxX, minY, maxY;
    private double averageY;

    // Границы области отображения после корректировки масштаба.
    private double viewMinX, viewMaxX, viewMinY, viewMaxY;
    private double scale;

    private static final int MARGIN = 12;
    private static final int MARKER_RADIUS = 5;

    // Вариант A8: длинный, два средних, длинный и короткий штрих.
    private final BasicStroke graphicsStroke = new BasicStroke(2.0f,
            BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10.0f,
            new float[] {16, 4, 8, 4, 8, 4, 16, 4, 4, 4}, 0.0f);
    private final BasicStroke axisStroke = new BasicStroke(2.0f);
    private final BasicStroke markerStroke = new BasicStroke(1.0f);

    public GraphicsDisplay() {
        setBackground(Color.WHITE);
    }

    public void showGraphics(Double[][] data) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("Файл не содержит точек.");
        }

        // Ищем действительные границы по всему массиву, даже если X не отсортирован.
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

        // Для горизонтальной, вертикальной линии или одной точки
        // создаём ненулевой диапазон, чтобы не делить на ноль.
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
        repaint();
    }

    public void setShowAxis(boolean showAxis) {
        this.showAxis = showAxis;
        repaint();
    }

    public void setShowMarkers(boolean showMarkers) {
        this.showMarkers = showMarkers;
        repaint();
    }

    public double getAverageY() {
        return averageY;
    }

    // Условие варианта A8 проверяется для всех точек исходного графика.
    public boolean isHighlighted(double y) {
        return y > 2 * averageY;
    }

    private boolean updateScale() {
        double width = getWidth() - 2.0 * MARGIN;
        double height = getHeight() - 2.0 * MARGIN;
        if (width <= 0 || height <= 0) {
            return false;
        }

        // Один и тот же масштаб по двум осям сохраняет пропорции графика.
        double scaleX = width / (maxX - minX);
        double scaleY = height / (maxY - minY);
        scale = Math.min(scaleX, scaleY);
        if (!Double.isFinite(scale) || scale <= 0) {
            return false;
        }

        // Вычисляем дополнительные поля, одинаковые с двух сторон.
        double extraX = (width / scale - (maxX - minX)) / 2;
        double extraY = (height / scale - (maxY - minY)) / 2;
        viewMinX = minX - extraX;
        viewMaxX = maxX + extraX;
        viewMinY = minY - extraY;
        viewMaxY = maxY + extraY;
        return Double.isFinite(viewMinX) && Double.isFinite(viewMaxX)
                && Double.isFinite(viewMinY) && Double.isFinite(viewMaxY);
    }

    // Перевод математических координат в пиксели экрана.
    protected Point2D.Double xyToPoint(double x, double y) {
        return new Point2D.Double(MARGIN + (x - viewMinX) * scale,
                MARGIN + (viewMaxY - y) * scale);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (graphicsData == null || !updateScale()) {
            return;
        }

        Graphics2D canvas = (Graphics2D) g.create();
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (showAxis) {
            paintAxis(canvas);
        }
        paintGraphics(canvas);
        if (showMarkers) {
            paintMarkers(canvas);
        }

        canvas.dispose();
    }

    protected void paintGraphics(Graphics2D canvas) {
        canvas.setStroke(graphicsStroke);
        canvas.setColor(Color.RED);

        // Соединяем соседние точки в порядке их записи в файле.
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
            // Обычные точки красные, удовлетворяющие условию — синие.
            canvas.setColor(isHighlighted(point[1]) ? Color.BLUE : Color.RED);
            Point2D.Double center = xyToPoint(point[0], point[1]);
            paintMarker(canvas, center);
        }
    }

    // Восьмилучевая звезда размером 11×11 пикселей (4 пересекающиеся линии).
    private void paintMarker(Graphics2D canvas, Point2D.Double center) {
        double x = center.x;
        double y = center.y;
        int r = MARKER_RADIUS;

        canvas.draw(new Line2D.Double(x - r, y, x + r, y));
        canvas.draw(new Line2D.Double(x, y - r, x, y + r));
        canvas.draw(new Line2D.Double(x - r, y - r, x + r, y + r));
        canvas.draw(new Line2D.Double(x - r, y + r, x + r, y - r));
    }

    protected void paintAxis(Graphics2D canvas) {
        canvas.setStroke(axisStroke);
        canvas.setColor(Color.BLACK);
        canvas.setFont(new Font("Serif", Font.BOLD, 18));

        // Ось Y рисуется, только когда X=0 находится в видимой области.
        if (viewMinX <= 0 && viewMaxX >= 0) {
            Point2D.Double top = xyToPoint(0, viewMaxY);
            Point2D.Double bottom = xyToPoint(0, viewMinY);
            canvas.draw(new Line2D.Double(top, bottom));
            canvas.draw(new Line2D.Double(top.x, top.y, top.x - 5, top.y + 12));
            canvas.draw(new Line2D.Double(top.x, top.y, top.x + 5, top.y + 12));
            canvas.drawString("y", (float) top.x + 8, (float) top.y + 18);
        }

        // Ось X рисуется, только когда Y=0 находится в видимой области.
        if (viewMinY <= 0 && viewMaxY >= 0) {
            Point2D.Double left = xyToPoint(viewMinX, 0);
            Point2D.Double right = xyToPoint(viewMaxX, 0);
            canvas.draw(new Line2D.Double(left, right));
            canvas.draw(new Line2D.Double(right.x, right.y, right.x - 12, right.y - 5));
            canvas.draw(new Line2D.Double(right.x, right.y, right.x - 12, right.y + 5));
            canvas.drawString("x", (float) right.x - 20, (float) right.y - 8);
        }
    }
}