package org.example;

import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.image.ImageObserver;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EventListener;
import java.util.List;
import java.util.Random;
import java.text.AttributedCharacterIterator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GamePanel 的单元测试类，覆盖所有 public 方法。
 */
public class GamePanelTest {

    private GamePanel gamePanel;

    /**
     * 自定义 Graphics 子类，用于记录绘制调用，替代 Mockito mock(Graphics.class)
     * （因为 Java 26 上 ByteBuddy 不支持 inline mock java.awt.Graphics）
     */
    private static class StubGraphics extends Graphics {
        final List<String> calls = new ArrayList<>();
        Color currentColor;
        Font currentFont;

        @Override
        public Graphics create() {
            calls.add("create");
            return this;
        }

        @Override
        public void translate(int x, int y) {
            calls.add("translate:" + x + "," + y);
        }

        @Override
        public Color getColor() {
            return currentColor;
        }

        @Override
        public void setColor(Color c) {
            currentColor = c;
            calls.add("setColor:" + c);
        }

        @Override
        public void setPaintMode() {
            calls.add("setPaintMode");
        }

        @Override
        public void setXORMode(Color c1) {
            calls.add("setXORMode:" + c1);
        }

        @Override
        public Font getFont() {
            return currentFont;
        }

        @Override
        public void setFont(Font font) {
            currentFont = font;
            calls.add("setFont:" + font);
        }

        @Override
        public java.awt.FontMetrics getFontMetrics(Font f) {
            return null;
        }

        @Override
        public Rectangle getClipBounds() {
            return null;
        }

        @Override
        public void clipRect(int x, int y, int width, int height) {
            calls.add("clipRect");
        }

        @Override
        public void setClip(int x, int y, int width, int height) {
            calls.add("setClip");
        }

        @Override
        public Shape getClip() {
            return null;
        }

        @Override
        public void setClip(Shape clip) {
            calls.add("setClip:shape");
        }

        @Override
        public void copyArea(int x, int y, int width, int height, int dx, int dy) {
            calls.add("copyArea");
        }

        @Override
        public void drawLine(int x1, int y1, int x2, int y2) {
            calls.add("drawLine:" + x1 + "," + y1 + "," + x2 + "," + y2);
        }

        @Override
        public void fillRect(int x, int y, int width, int height) {
            calls.add("fillRect:" + x + "," + y + "," + width + "," + height);
        }

        @Override
        public void clearRect(int x, int y, int width, int height) {
            calls.add("clearRect");
        }

        @Override
        public void drawRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight) {
            calls.add("drawRoundRect");
        }

        @Override
        public void fillRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight) {
            calls.add("fillRoundRect");
        }

        @Override
        public void drawOval(int x, int y, int width, int height) {
            calls.add("drawOval:" + x + "," + y + "," + width + "," + height);
        }

        @Override
        public void fillOval(int x, int y, int width, int height) {
            calls.add("fillOval:" + x + "," + y + "," + width + "," + height);
        }

        @Override
        public void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
            calls.add("drawArc");
        }

        @Override
        public void fillArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
            calls.add("fillArc");
        }

        @Override
        public void drawPolyline(int[] xPoints, int[] yPoints, int nPoints) {
            calls.add("drawPolyline");
        }

        @Override
        public void drawPolygon(int[] xPoints, int[] yPoints, int nPoints) {
            calls.add("drawPolygon");
        }

        @Override
        public void fillPolygon(int[] xPoints, int[] yPoints, int nPoints) {
            calls.add("fillPolygon");
        }

        @Override
        public void drawString(String str, int x, int y) {
            calls.add("drawString:" + str + "," + x + "," + y);
        }

        @Override
        public void drawString(AttributedCharacterIterator iterator, int x, int y) {
            calls.add("drawString:iterator");
        }

        @Override
        public boolean drawImage(java.awt.Image img, int x, int y, ImageObserver observer) {
            calls.add("drawImage");
            return false;
        }

        @Override
        public boolean drawImage(java.awt.Image img, int x, int y, int width, int height, ImageObserver observer) {
            calls.add("drawImage:wh");
            return false;
        }

        @Override
        public boolean drawImage(java.awt.Image img, int x, int y, Color bgcolor, ImageObserver observer) {
            calls.add("drawImage:bg");
            return false;
        }

        @Override
        public boolean drawImage(java.awt.Image img, int x, int y, int width, int height, Color bgcolor, ImageObserver observer) {
            calls.add("drawImage:whbg");
            return false;
        }

        @Override
        public boolean drawImage(java.awt.Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2, ImageObserver observer) {
            calls.add("drawImage:full");
            return false;
        }

        @Override
        public boolean drawImage(java.awt.Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2, Color bgcolor, ImageObserver observer) {
            calls.add("drawImage:fullbg");
            return false;
        }

        @Override
        public void dispose() {
            calls.add("dispose");
        }

        // 辅助方法：检查是否包含特定调用
        boolean hasCall(String prefix) {
            return calls.stream().anyMatch(c -> c.startsWith(prefix));
        }

        boolean hasCallContaining(String substring) {
            return calls.stream().anyMatch(c -> c.contains(substring));
        }
    }

    /**
     * 辅助方法：通过反射获取 GamePanel 的私有字段值
     */
    @SuppressWarnings("unchecked")
    private <T> T getField(String fieldName) {
        try {
            Field field = GamePanel.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T) field.get(gamePanel);
        } catch (Exception e) {
            throw new RuntimeException("Failed to access field: " + fieldName, e);
        }
    }

    /**
     * 辅助方法：通过反射设置 GamePanel 的私有字段值
     */
    private void setField(String fieldName, Object value) {
        try {
            Field field = GamePanel.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(gamePanel, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field: " + fieldName, e);
        }
    }

    /**
     * 辅助方法：停止 GamePanel 中的 Timer，避免测试间干扰
     */
    private void stopTimer() {
        try {
            Timer timer = getField("timer");
            if (timer != null) {
                timer.stop();
            }
        } catch (Exception ignored) {
        }
    }

    @BeforeEach
    void setUp() {
        gamePanel = new GamePanel();
        stopTimer();
    }

    // ========== startGame() 测试 ==========

    // 测试场景：startGame() 调用后 running 应为 true
    @Test
    @DisplayName("startGame 后 running 应为 true")
    public void testStartGameSetsRunningTrue() {
        setField("running", false);
        gamePanel.startGame();
        stopTimer();

        boolean running = getField("running");
        assertTrue(running, "startGame() 应将 running 设为 true");
    }

    // 测试场景：startGame() 应创建并启动一个新的 Timer
    @Test
    @DisplayName("startGame 后 timer 不应为 null 且正在运行")
    public void testStartGameCreatesAndStartsTimer() {
        setField("running", false);
        gamePanel.startGame();

        Timer timer = getField("timer");
        assertNotNull(timer, "startGame() 应创建 timer");
        assertTrue(timer.isRunning(), "timer 应处于运行状态");

        timer.stop();
    }

    // 测试场景：startGame() 应调用 newApple() 生成苹果位置
    @Test
    @DisplayName("startGame 后苹果坐标应在合法范围内")
    public void testStartGameGeneratesApplePosition() {
        setField("running", false);
        gamePanel.startGame();
        stopTimer();

        int appleX = getField("appleX");
        int appleY = getField("appleY");
        int screenWidth = 600;
        int screenHeight = 600;
        int unitSize = 25;

        assertTrue(appleX >= 0 && appleX < screenWidth,
                "appleX 应在 [0, SCREEN_WIDTH) 范围内，实际值: " + appleX);
        assertTrue(appleY >= 0 && appleY < screenHeight,
                "appleY 应在 [0, SCREEN_HEIGHT) 范围内，实际值: " + appleY);
        assertEquals(0, appleX % unitSize, "appleX 应为 UNIT_SIZE 的整数倍");
        assertEquals(0, appleY % unitSize, "appleY 应为 UNIT_SIZE 的整数倍");
    }

    // ========== newApple() 测试 ==========

    // 测试场景：newApple() 生成的苹果坐标应在合法范围内
    @Test
    @DisplayName("newApple 生成的苹果坐标应在合法范围内")
    public void testNewAppleGeneratesValidCoordinates() {
        for (int i = 0; i < 50; i++) {
            gamePanel.newApple();
            int appleX = getField("appleX");
            int appleY = getField("appleY");

            assertTrue(appleX >= 0 && appleX < 600,
                    "appleX 应在合法范围内，第 " + i + " 次迭代，值: " + appleX);
            assertTrue(appleY >= 0 && appleY < 600,
                    "appleY 应在合法范围内，第 " + i + " 次迭代，值: " + appleY);
            assertEquals(0, appleX % 25, "appleX 应为 UNIT_SIZE 的整数倍");
            assertEquals(0, appleY % 25, "appleY 应为 UNIT_SIZE 的整数倍");
        }
    }

    // 测试场景：newApple() 使用固定种子的 Random 应生成确定性的苹果坐标
    @Test
    @DisplayName("newApple 使用固定 Random 种子生成确定性坐标")
    public void testNewAppleWithFixedRandom() {
        setField("random", new Random(42));
        gamePanel.newApple();

        int appleX = getField("appleX");
        // 用相同种子验证 appleX
        Random verifyRandom = new Random(42);
        int verifyX = verifyRandom.nextInt(24) * 25;
        assertEquals(verifyX, appleX, "使用相同种子的 Random 应生成相同的 appleX");
    }

    // ========== move() 测试 ==========

    // 测试场景：向右移动时蛇头 x 坐标增加 UNIT_SIZE
    @Test
    @DisplayName("向右移动时蛇头 x 坐标增加 UNIT_SIZE")
    public void testMoveRight() {
        setField("direction", 'R');
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.move();

        int[] newX = getField("x");
        assertEquals(125, newX[0], "向右移动后蛇头 x 应增加 25");
    }

    // 测试场景：向左移动时蛇头 x 坐标减少 UNIT_SIZE
    @Test
    @DisplayName("向左移动时蛇头 x 坐标减少 UNIT_SIZE")
    public void testMoveLeft() {
        setField("direction", 'L');
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.move();

        int[] newX = getField("x");
        assertEquals(75, newX[0], "向左移动后蛇头 x 应减少 25");
    }

    // 测试场景：向上移动时蛇头 y 坐标减少 UNIT_SIZE
    @Test
    @DisplayName("向上移动时蛇头 y 坐标减少 UNIT_SIZE")
    public void testMoveUp() {
        setField("direction", 'U');
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.move();

        int[] newY = getField("y");
        assertEquals(75, newY[0], "向上移动后蛇头 y 应减少 25");
    }

    // 测试场景：向下移动时蛇头 y 坐标增加 UNIT_SIZE
    @Test
    @DisplayName("向下移动时蛇头 y 坐标增加 UNIT_SIZE")
    public void testMoveDown() {
        setField("direction", 'D');
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.move();

        int[] newY = getField("y");
        assertEquals(125, newY[0], "向下移动后蛇头 y 应增加 25");
    }

    // 测试场景：移动时身体部分应跟随头部移动
    @Test
    @DisplayName("移动时身体部分应跟随头部")
    public void testMoveBodyFollowsHead() {
        setField("direction", 'R');
        setField("bodyParts", 3);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 75;  y[0] = 0;
        x[1] = 50;  y[1] = 0;
        x[2] = 25;  y[2] = 0;
        setField("x", x);
        setField("y", y);

        gamePanel.move();

        int[] newX = getField("x");
        int[] newY = getField("y");
        assertEquals(100, newX[0], "头部 x 应为 100");
        assertEquals(0, newY[0], "头部 y 应为 0");
        assertEquals(75, newX[1], "第一节身体 x 应为原头部 x");
        assertEquals(0, newY[1], "第一节身体 y 应为原头部 y");
        assertEquals(50, newX[2], "第二节身体 x 应为原第一节身体 x");
        assertEquals(0, newY[2], "第二节身体 y 应为原第一节身体 y");
    }

    // ========== checkApple() 测试 ==========

    // 测试场景：蛇头与苹果重合时，bodyParts 和 applesEaten 应增加
    @Test
    @DisplayName("蛇头与苹果重合时 bodyParts 和 applesEaten 应增加")
    public void testCheckAppleWhenHeadOnApple() {
        setField("bodyParts", 6);
        setField("applesEaten", 0);
        setField("appleX", 100);
        setField("appleY", 100);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.checkApple();

        int bodyParts = getField("bodyParts");
        int applesEaten = getField("applesEaten");
        assertEquals(7, bodyParts, "bodyParts 应从 6 增加到 7");
        assertEquals(1, applesEaten, "applesEaten 应从 0 增加到 1");
    }

    // 测试场景：蛇头与苹果不重合时，bodyParts 和 applesEaten 不变
    @Test
    @DisplayName("蛇头与苹果不重合时 bodyParts 和 applesEaten 不变")
    public void testCheckAppleWhenHeadNotOnApple() {
        setField("bodyParts", 6);
        setField("applesEaten", 0);
        setField("appleX", 200);
        setField("appleY", 200);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.checkApple();

        int bodyParts = getField("bodyParts");
        int applesEaten = getField("applesEaten");
        assertEquals(6, bodyParts, "bodyParts 应保持不变");
        assertEquals(0, applesEaten, "applesEaten 应保持不变");
    }

    // 测试场景：吃到苹果后应生成新的苹果位置
    @Test
    @DisplayName("吃到苹果后应生成新的苹果位置")
    public void testCheckAppleGeneratesNewApplePosition() {
        setField("bodyParts", 6);
        setField("applesEaten", 0);
        setField("appleX", 100);
        setField("appleY", 100);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.checkApple();

        int newAppleX = getField("appleX");
        int newAppleY = getField("appleY");
        assertTrue(newAppleX >= 0 && newAppleX < 600, "新 appleX 应在合法范围内");
        assertTrue(newAppleY >= 0 && newAppleY < 600, "新 appleY 应在合法范围内");
    }

    // ========== checkCollisions() 测试 ==========

    // 测试场景：蛇头碰到自身时 running 应设为 false
    @Test
    @DisplayName("蛇头碰到自身时 running 应设为 false")
    public void testCheckCollisionsSelfCollision() {
        setField("running", true);
        setField("bodyParts", 4);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100; y[0] = 100;
        x[1] = 75;  y[1] = 100;
        x[2] = 50;  y[2] = 100;
        x[3] = 100; y[3] = 100;  // 身体部分与头部重合
        setField("x", x);
        setField("y", y);

        gamePanel.checkCollisions();

        boolean running = getField("running");
        assertFalse(running, "蛇头碰到自身时 running 应为 false");
    }

    // 测试场景：蛇头碰到左边界时 running 应设为 false
    @Test
    @DisplayName("蛇头碰到左边界时 running 应设为 false")
    public void testCheckCollisionsLeftBoundary() {
        setField("running", true);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = -25;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.checkCollisions();

        boolean running = getField("running");
        assertFalse(running, "蛇头碰到左边界时 running 应为 false");
    }

    // 测试场景：蛇头碰到右边界时 running 应设为 false
    @Test
    @DisplayName("蛇头碰到右边界时 running 应设为 false")
    public void testCheckCollisionsRightBoundary() {
        setField("running", true);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 600;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.checkCollisions();

        boolean running = getField("running");
        assertFalse(running, "蛇头碰到右边界时 running 应为 false");
    }

    // 测试场景：蛇头碰到上边界时 running 应设为 false
    @Test
    @DisplayName("蛇头碰到上边界时 running 应设为 false")
    public void testCheckCollisionsTopBoundary() {
        setField("running", true);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = -25;
        setField("x", x);
        setField("y", y);

        gamePanel.checkCollisions();

        boolean running = getField("running");
        assertFalse(running, "蛇头碰到上边界时 running 应为 false");
    }

    // 测试场景：蛇头碰到下边界时 running 应设为 false
    @Test
    @DisplayName("蛇头碰到下边界时 running 应设为 false")
    public void testCheckCollisionsBottomBoundary() {
        setField("running", true);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100;
        y[0] = 600;
        setField("x", x);
        setField("y", y);

        gamePanel.checkCollisions();

        boolean running = getField("running");
        assertFalse(running, "蛇头碰到下边界时 running 应为 false");
    }

    // 测试场景：蛇头在合法位置且无自身碰撞时 running 应保持 true
    @Test
    @DisplayName("无碰撞时 running 应保持 true")
    public void testCheckCollisionsNoCollision() {
        setField("running", true);
        setField("bodyParts", 3);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100; y[0] = 100;
        x[1] = 75;  y[1] = 100;
        x[2] = 50;  y[2] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.checkCollisions();

        boolean running = getField("running");
        assertTrue(running, "无碰撞时 running 应保持 true");
    }

    // 测试场景：碰撞发生时 timer 应停止
    @Test
    @DisplayName("碰撞发生时 timer 应停止")
    public void testCheckCollisionsStopsTimer() {
        setField("running", true);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = -25;
        y[0] = 100;
        setField("x", x);
        setField("y", y);

        gamePanel.checkCollisions();

        Timer timer = getField("timer");
        assertFalse(timer.isRunning(), "碰撞后 timer 应停止");
    }

    // ========== draw() 测试 ==========

    // 测试场景：running 为 true 时 draw 应绘制苹果、蛇身和分数
    @Test
    @DisplayName("running 为 true 时 draw 应调用 Graphics 绘制方法")
    public void testDrawWhenRunning() {
        setField("running", true);
        setField("applesEaten", 5);
        setField("bodyParts", 6);
        setField("appleX", 50);
        setField("appleY", 50);
        StubGraphics g = new StubGraphics();

        gamePanel.draw(g);

        // 验证绘制了苹果（红色填充椭圆）
        assertTrue(g.hasCall("fillOval:50,50,25,25"), "应绘制苹果在 (50,50)");
        assertTrue(g.calls.contains("setColor:java.awt.Color[r=255,g=0,b=0]"),
                "应设置红色绘制苹果");
        // 验证绘制了蛇头（绿色）
        assertTrue(g.calls.contains("setColor:java.awt.Color[r=0,g=255,b=0]"),
                "应设置绿色绘制蛇头");
        // 验证绘制了分数文本
        assertTrue(g.hasCallContaining("得分"), "应绘制得分文本");
    }

    // 测试场景：running 为 false 时 draw 应调用 gameOver
    @Test
    @DisplayName("running 为 false 时 draw 应调用 gameOver")
    public void testDrawWhenNotRunning() {
        setField("running", false);
        StubGraphics g = new StubGraphics();

        gamePanel.draw(g);

        // gameOver 会设置红色并绘制"游戏结束"
        assertTrue(g.hasCallContaining("游戏结束"), "应绘制游戏结束文本");
    }

    // 测试场景：draw 应正确绘制蛇身（非头部部分使用不同颜色）
    @Test
    @DisplayName("draw 应为蛇身非头部部分使用深绿色")
    public void testDrawBodyPartsColor() {
        setField("running", true);
        setField("applesEaten", 0);
        setField("bodyParts", 3);
        setField("appleX", 200);
        setField("appleY", 200);
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 100; y[0] = 0;
        x[1] = 75;  y[1] = 0;
        x[2] = 50;  y[2] = 0;
        setField("x", x);
        setField("y", y);
        StubGraphics g = new StubGraphics();

        gamePanel.draw(g);

        // 验证蛇身非头部使用了深绿色 new Color(45, 180, 0)
        assertTrue(g.calls.contains("setColor:java.awt.Color[r=45,g=180,b=0]"),
                "蛇身非头部应使用深绿色");
        assertTrue(g.hasCall("fillRect:75,0,25,25"), "应绘制第一节身体");
        assertTrue(g.hasCall("fillRect:50,0,25,25"), "应绘制第二节身体");
    }

    // ========== gameOver() 测试 ==========

    // 测试场景：gameOver 应绘制游戏结束文本和最终得分
    @Test
    @DisplayName("gameOver 应绘制游戏结束文本和最终得分")
    public void testGameOverDrawsEndScreen() {
        setField("applesEaten", 10);
        StubGraphics g = new StubGraphics();

        gamePanel.gameOver(g);

        // 验证绘制了"游戏结束"
        assertTrue(g.hasCallContaining("游戏结束"), "应绘制游戏结束文本");
        // 验证绘制了最终得分
        assertTrue(g.hasCallContaining("最终得分: 10"), "应绘制最终得分 10");
        // 验证绘制了重新开始提示
        assertTrue(g.hasCallContaining("按空格键重新开始"), "应绘制重新开始提示");
    }

    // 测试场景：gameOver 应在正确位置绘制文本
    @Test
    @DisplayName("gameOver 应在屏幕中央位置绘制文本")
    public void testGameOverDrawsAtCorrectPosition() {
        setField("applesEaten", 0);
        StubGraphics g = new StubGraphics();

        gamePanel.gameOver(g);

        // "游戏结束" 位于 (600/2 - 125, 600/2) = (175, 300)
        assertTrue(g.hasCall("drawString:游戏结束,175,300"),
                "游戏结束应在 (175, 300)");
        // "最终得分: 0" 位于 (600/2 - 80, 600/2 + 50) = (220, 350)
        assertTrue(g.hasCall("drawString:最终得分: 0,220,350"),
                "最终得分应在 (220, 350)");
        // "按空格键重新开始" 位于 (600/2 - 75, 600/2 + 90) = (225, 390)
        assertTrue(g.hasCall("drawString:按空格键重新开始,225,390"),
                "重新开始提示应在 (225, 390)");
    }

    // 测试场景：gameOver 应设置正确的颜色
    @Test
    @DisplayName("gameOver 应设置红色、白色和黄色")
    public void testGameOverSetsCorrectColors() {
        setField("applesEaten", 0);
        StubGraphics g = new StubGraphics();

        gamePanel.gameOver(g);

        assertTrue(g.calls.contains("setColor:java.awt.Color[r=255,g=0,b=0]"),
                "应设置红色绘制游戏结束标题");
        assertTrue(g.calls.contains("setColor:java.awt.Color[r=255,g=255,b=255]"),
                "应设置白色绘制最终得分");
        assertTrue(g.calls.contains("setColor:java.awt.Color[r=255,g=255,b=0]"),
                "应设置黄色绘制重新开始提示");
    }

    // ========== paintComponent() 测试 ==========

    // 测试场景：paintComponent 应调用 draw 方法
    @Test
    @DisplayName("paintComponent 应委托给 draw 方法绘制")
    public void testPaintComponentCallsDraw() {
        setField("running", true);
        setField("applesEaten", 0);
        setField("bodyParts", 6);
        setField("appleX", 100);
        setField("appleY", 100);
        StubGraphics g = new StubGraphics();

        gamePanel.paintComponent(g);

        // paintComponent 调用 super.paintComponent(g) 后调用 draw(g)
        // 验证 draw 中的操作被执行（如设置红色绘制苹果）
        assertTrue(g.hasCallContaining("fillOval"), "paintComponent 应触发绘制苹果");
    }

    // ========== MyKeyAdapter 测试 ==========

    // 测试场景：按下左键且当前方向不是右时，方向应变为左
    @Test
    @DisplayName("按下左键且当前方向不是右时方向应变为左")
    public void testKeyPressedLeftWhenNotRight() {
        setField("direction", 'U');
        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_LEFT, ' ');

        adapter.keyPressed(event);

        char direction = getField("direction");
        assertEquals('L', direction, "按下左键后方向应为 'L'");
    }

    // 测试场景：按下左键但当前方向是右时，方向不应改变
    @Test
    @DisplayName("按下左键但当前方向是右时方向不应改变")
    public void testKeyPressedLeftWhenRight() {
        setField("direction", 'R');
        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_LEFT, ' ');

        adapter.keyPressed(event);

        char direction = getField("direction");
        assertEquals('R', direction, "当前方向为右时按左键方向不应改变");
    }

    // 测试场景：按下右键且当前方向不是左时，方向应变为右
    @Test
    @DisplayName("按下右键且当前方向不是左时方向应变为右")
    public void testKeyPressedRightWhenNotLeft() {
        setField("direction", 'U');
        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_RIGHT, ' ');

        adapter.keyPressed(event);

        char direction = getField("direction");
        assertEquals('R', direction, "按下右键后方向应为 'R'");
    }

    // 测试场景：按下右键但当前方向是左时，方向不应改变
    @Test
    @DisplayName("按下右键但当前方向是左时方向不应改变")
    public void testKeyPressedRightWhenLeft() {
        setField("direction", 'L');
        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_RIGHT, ' ');

        adapter.keyPressed(event);

        char direction = getField("direction");
        assertEquals('L', direction, "当前方向为左时按右键方向不应改变");
    }

    // 测试场景：按下上键且当前方向不是下时，方向应变为上
    @Test
    @DisplayName("按下上键且当前方向不是下时方向应变为上")
    public void testKeyPressedUpWhenNotDown() {
        setField("direction", 'R');
        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_UP, ' ');

        adapter.keyPressed(event);

        char direction = getField("direction");
        assertEquals('U', direction, "按下上键后方向应为 'U'");
    }

    // 测试场景：按下上键但当前方向是下时，方向不应改变
    @Test
    @DisplayName("按下上键但当前方向是下时方向不应改变")
    public void testKeyPressedUpWhenDown() {
        setField("direction", 'D');
        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_UP, ' ');

        adapter.keyPressed(event);

        char direction = getField("direction");
        assertEquals('D', direction, "当前方向为下时按上键方向不应改变");
    }

    // 测试场景：按下下键且当前方向不是上时，方向应变为下
    @Test
    @DisplayName("按下下键且当前方向不是上时方向应变为下")
    public void testKeyPressedDownWhenNotUp() {
        setField("direction", 'R');
        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_DOWN, ' ');

        adapter.keyPressed(event);

        char direction = getField("direction");
        assertEquals('D', direction, "按下下键后方向应为 'D'");
    }

    // 测试场景：按下下键但当前方向是上时，方向不应改变
    @Test
    @DisplayName("按下下键但当前方向是上时方向不应改变")
    public void testKeyPressedDownWhenUp() {
        setField("direction", 'U');
        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_DOWN, ' ');

        adapter.keyPressed(event);

        char direction = getField("direction");
        assertEquals('U', direction, "当前方向为上时按下键方向不应改变");
    }

    // 测试场景：游戏结束时按空格键应重置游戏状态并重新开始
    @Test
    @DisplayName("游戏结束时按空格键应重置游戏状态")
    public void testKeyPressedSpaceWhenGameOver() {
        setField("running", false);
        setField("bodyParts", 10);
        setField("applesEaten", 5);
        setField("direction", 'U');
        int[] x = getField("x");
        int[] y = getField("y");
        x[0] = 200; y[0] = 200;
        setField("x", x);
        setField("y", y);

        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, ' ');

        adapter.keyPressed(event);
        stopTimer();

        int bodyParts = getField("bodyParts");
        int applesEaten = getField("applesEaten");
        char direction = getField("direction");
        boolean running = getField("running");

        assertEquals(6, bodyParts, "重置后 bodyParts 应为 6");
        assertEquals(0, applesEaten, "重置后 applesEaten 应为 0");
        assertEquals('R', direction, "重置后 direction 应为 'R'");
        assertTrue(running, "重置后 running 应为 true");
    }

    // 测试场景：游戏运行时按空格键不应重置游戏
    @Test
    @DisplayName("游戏运行时按空格键不应重置游戏")
    public void testKeyPressedSpaceWhenRunning() {
        setField("running", true);
        setField("bodyParts", 10);
        setField("applesEaten", 5);

        GamePanel.MyKeyAdapter adapter = gamePanel.new MyKeyAdapter();
        KeyEvent event = new KeyEvent(gamePanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, ' ');

        adapter.keyPressed(event);

        int bodyParts = getField("bodyParts");
        int applesEaten = getField("applesEaten");
        assertEquals(10, bodyParts, "游戏运行时按空格键 bodyParts 不应改变");
        assertEquals(5, applesEaten, "游戏运行时按空格键 applesEaten 不应改变");
    }

    // ========== Timer ActionListener 测试 ==========

    // 测试场景：Timer 触发时 running 为 true 应执行 move、checkApple、checkCollisions
    @Test
    @DisplayName("Timer 触发且 running 为 true 时应执行游戏逻辑")
    public void testTimerActionWhenRunning() {
        setField("running", true);
        setField("direction", 'R');
        setField("bodyParts", 3);
        setField("appleX", 200);
        setField("appleY", 200);
        int[] x = getField("x");
        int[] y = getField("y");
        int originalX = x[0];
        int originalY = y[0];
        setField("x", x);
        setField("y", y);

        // 模拟 Timer 的 ActionListener 触发
        Timer timer = getField("timer");
        EventListener[] listeners = timer.getListeners(ActionListener.class);
        ActionEvent event = new ActionEvent(timer, ActionEvent.ACTION_PERFORMED, "timer");
        for (EventListener listener : listeners) {
            ((ActionListener) listener).actionPerformed(event);
        }

        int[] newX = getField("x");
        // 验证 move() 被执行了（蛇头位置应改变）
        assertNotEquals(originalX, newX[0], "Timer 触发后蛇头位置应改变");
    }

    // 测试场景：Timer 触发时 running 为 false 不应执行游戏逻辑
    @Test
    @DisplayName("Timer 触发且 running 为 false 时不应执行游戏逻辑")
    public void testTimerActionWhenNotRunning() {
        setField("running", false);
        setField("direction", 'R');
        setField("bodyParts", 3);
        int[] x = getField("x");
        int[] y = getField("y");
        int originalX = x[0];
        setField("x", x);
        setField("y", y);

        // 模拟 Timer 的 ActionListener 触发
        Timer timer = getField("timer");
        EventListener[] listeners = timer.getListeners(ActionListener.class);
        ActionEvent event = new ActionEvent(timer, ActionEvent.ACTION_PERFORMED, "timer");
        for (EventListener listener : listeners) {
            ((ActionListener) listener).actionPerformed(event);
        }

        int[] newX = getField("x");
        // running 为 false 时 move 不应执行，蛇头位置不变
        assertEquals(originalX, newX[0], "running 为 false 时蛇头位置不应改变");
    }
}
