package ca.sfu.cmpt276.insidethemist;

import ca.sfu.cmpt276.insidethemist.game.Board;
import ca.sfu.cmpt276.insidethemist.game.BonusItem;
import ca.sfu.cmpt276.insidethemist.game.Cell;
import ca.sfu.cmpt276.insidethemist.game.Direction;
import ca.sfu.cmpt276.insidethemist.game.Engine;
import ca.sfu.cmpt276.insidethemist.game.Entity;
import ca.sfu.cmpt276.insidethemist.game.Enemy;
import ca.sfu.cmpt276.insidethemist.game.Gear;
import ca.sfu.cmpt276.insidethemist.game.Killer;
import ca.sfu.cmpt276.insidethemist.game.Player;
import ca.sfu.cmpt276.insidethemist.game.Trap;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Renders the Board and its contents to a Canvas.
 */
public class BoardRenderer {

    private final Canvas canvas;
    private final int tileSize;
    private final int viewWidth;
    private final int viewHeight;

    private static class ViewContext {
        final GraphicsContext gc;
        final Board board;
        final double cameraX;
        final double cameraY;
        final int startX, startY, endX, endY;

        ViewContext(GraphicsContext gc, Board board,
                    double cameraX, double cameraY,
                    int startX, int startY, int endX, int endY) {
            this.gc = gc;
            this.board = board;
            this.cameraX = cameraX;
            this.cameraY = cameraY;
            this.startX = startX;
            this.startY = startY;
            this.endX = endX;
            this.endY = endY;
        }
    }

    /**
     * Creates a new renderer.
     * @param canvas the target canvas
     * @param tileSize size of the tiles in pixles
     * @param viewWidth width of the visible area
     * @param viewHeight height of the visible area
     */
    public BoardRenderer(Canvas canvas, int tileSize, int viewWidth, int viewHeight) {
        this.canvas = canvas;
        this.tileSize = tileSize;
        this.viewWidth = viewWidth;
        this.viewHeight = viewHeight;
    }

    /**
     * Draws the entire board state.
     * @param board the game data
     * @param cameraX x pos of the camara
     * @param cameraY y pos of the camera
     */
    public void render(Board board, double cameraX, double cameraY) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (board == null) return;
        Player player = board.getPlayer();
        if (player == null) return;

        final int TILE = tileSize;

        int startX = (int) (cameraX / TILE);
        int startY = (int) (cameraY / TILE);
        int endX   = Math.min(board.getWidth(),  startX + viewWidth  + 1);
        int endY   = Math.min(board.getHeight(), startY + viewHeight + 1);

        ViewContext ctx = new ViewContext(gc, board, cameraX, cameraY, startX, startY, endX, endY);

        renderGround(ctx);
        renderEngines(ctx);
        renderGears(ctx);
        renderTraps(ctx);
        renderBonusItems(ctx);
        renderExit(ctx);
        renderMist(ctx);

        renderWallsBottom(ctx, player);
        renderPlayer(ctx, player);
        renderEnemies(ctx);
        renderWallsTop(ctx, player);
    }

    //  Ground

    /**
     * Draws the background tiles.
     * @param ctx the view context
     */
    private void renderGround(ViewContext ctx) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        for (int y = ctx.startY; y < ctx.endY; y++) {
            for (int x = ctx.startX; x < ctx.endX; x++) {
                double px = (x - ctx.cameraX / TILE) * TILE;
                double py = (y - ctx.cameraY / TILE) * TILE;

                Cell c = ctx.board.getCell(y, x);
                Image img = (c.getGround() == Cell.Ground.FOREST)
                        ? tm.environment.forestFloor
                        : tm.environment.factoryFloor;

                ctx.gc.drawImage(img, px, py, TILE, TILE);
            }
        }
    }

    // Engines

    private void renderEngines(ViewContext ctx) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        for (Engine e : ctx.board.getEngines()) {
            int ex = e.getX(), ey = e.getY();
            if (ex >= ctx.startX && ex < ctx.endX && ey >= ctx.startY && ey < ctx.endY) {
                double px = (ex - ctx.cameraX / TILE) * TILE;
                double py = (ey - ctx.cameraY / TILE) * TILE;
                Image img = e.isRepaired()
                        ? tm.items.engineRepaired
                        : tm.items.engine;
                ctx.gc.drawImage(img, px, py, TILE, TILE);
            }
        }
    }

    //  Gears

    private double glowTime = 0.0;


    /**
     * Updates the animation timer.
     * @param delta time passed since last frmae
     */
    public void updateGlow(double delta) {
        glowTime += delta;
    }

    private void renderGears(ViewContext ctx) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();
        GraphicsContext gc = ctx.gc;

        double glow = 0.5 + 0.5 * Math.sin(glowTime * 3.0);
        for (Gear g : ctx.board.getGears()) {
            int gx = g.getPosition().getX();
            int gy = g.getPosition().getY();
            if (gx >= ctx.startX && gx < ctx.endX && gy >= ctx.startY && gy < ctx.endY) {
                double px = (gx - ctx.cameraX / TILE) * TILE;
                double py = (gy - ctx.cameraY / TILE) * TILE;

                double scale = 1.15;
                double w = TILE * scale;
                double h = TILE * scale;

                gc.setGlobalAlpha(0.75 * glow);
                gc.drawImage(
                    tm.items.gear,
                    px - (w - TILE) / 2,
                    py - (h - TILE) / 2,
                    w, h
                );
                gc.setGlobalAlpha(1.0);
                gc.drawImage(tm.items.gear, px, py, TILE, TILE);
            }
        }
    }

    //  Traps 

    private void renderTraps(ViewContext ctx) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        for (Trap t : ctx.board.getTraps()) {
            int tx = t.getX(), ty = t.getY();
            if (tx >= ctx.startX && tx < ctx.endX && ty >= ctx.startY && ty < ctx.endY) {
                double px = (tx - ctx.cameraX / TILE) * TILE;
                double py = (ty - ctx.cameraY / TILE) * TILE;
                ctx.gc.drawImage(tm.items.trap, px, py, TILE, TILE);
            }
        }
    }

    //  Bonus items 

    private void renderBonusItems(ViewContext ctx) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        for (BonusItem b : ctx.board.getBonusItems()) {
            int bx = b.getPosition().getX();
            int by = b.getPosition().getY();
            if (bx >= ctx.startX && bx < ctx.endX && by >= ctx.startY && by < ctx.endY) {
                double px = (bx - ctx.cameraX / TILE) * TILE;
                double py = (by - ctx.cameraY / TILE) * TILE;
                Image img = (b.getType() == BonusItem.Type.MEDKIT)
                        ? tm.items.bonusMedkit
                        : tm.items.bonusMap;
                ctx.gc.drawImage(img, px, py, TILE, TILE);
            }
        }
    }

    //  Exit 

    private void renderExit(ViewContext ctx) {
        if (ctx.board.getExit() == null) {
            return;
        }

        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        int ex = ctx.board.getExit().getX();
        int ey = ctx.board.getExit().getY();
        if (ex >= ctx.startX && ex < ctx.endX && ey >= ctx.startY && ey < ctx.endY) {
            double px = (ex - ctx.cameraX / TILE) * TILE;
            double py = (ey - ctx.cameraY / TILE) * TILE;
            ctx.gc.drawImage(tm.items.exit, px, py, TILE, TILE);
        }
    }

    //  Mist 

    private void renderMist(ViewContext ctx) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        for (int y = ctx.startY; y < ctx.endY; y++) {
            for (int x = ctx.startX; x < ctx.endX; x++) {
                if (ctx.board.getCell(y, x).hasMist()) {
                    double px = (x - ctx.cameraX / TILE) * TILE;
                    double py = (y - ctx.cameraY / TILE) * TILE;
                    ctx.gc.drawImage(tm.items.mistOverlay, px, py, TILE, TILE);
                }
            }
        }
    }

    //  Player 

    private void renderPlayer(ViewContext ctx, Player player) {
        TileManager tm = TileManager.get();

        int frame = (int) ((System.currentTimeMillis() / 150) % SpriteSet.FRAMES);

        Image[] frames = switch (player.getFacing()) {
            case UP    -> tm.playerSprites.up;
            case DOWN  -> tm.playerSprites.down;
            case LEFT  -> tm.playerSprites.left;
            case RIGHT -> tm.playerSprites.right;
        };

        double scale = 2.0;
        double drawWidth  = tileSize * scale;
        double drawHeight = tileSize * scale;

        double ppx = (player.getX() - ctx.cameraX / tileSize) * tileSize
                - (drawWidth - tileSize) / 2.0;
        double ppy = (player.getY() - ctx.cameraY / tileSize) * tileSize
                - (drawHeight - tileSize);

        ctx.gc.drawImage(frames[frame], ppx, ppy, drawWidth, drawHeight);
    }

    private double computePlayerFeetY(ViewContext ctx, Player player) {
        double scale = 2.0;
        double drawHeight = tileSize * scale;
        double ppy = (player.getY() - ctx.cameraY / tileSize) * tileSize
                - (drawHeight - tileSize);
        return ppy + drawHeight;
    }

    //  Enemies & Killer 

    private void renderEnemies(ViewContext ctx) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        for (Entity ent : ctx.board.getEntities()) {
            if (ent instanceof Enemy) {
                Enemy enemy = (Enemy) ent;
                int ex = enemy.getX(), ey = enemy.getY();
                if (ex >= ctx.startX && ex < ctx.endX && ey >= ctx.startY && ey < ctx.endY) {

                    int enemyFrame = (int) ((System.currentTimeMillis() / 200
                            + enemy.hashCode()) % SpriteSet.FRAMES);

                    Direction enemyFace = enemy.getFacing();
                    Image[] enemyFrames = switch (enemyFace) {
                        case UP    -> tm.enemySprites.up;
                        case DOWN  -> tm.enemySprites.down;
                        case LEFT  -> tm.enemySprites.left;
                        case RIGHT -> tm.enemySprites.right;
                    };

                    double enemyScale = 2.0;
                    double enemyDrawWidth  = tileSize * enemyScale;
                    double enemyDrawHeight = tileSize * enemyScale;
                    double epx = (ex - ctx.cameraX / tileSize) * tileSize
                            - (enemyDrawWidth - tileSize) / 2.0;
                    double epy = (ey - ctx.cameraY / tileSize) * tileSize
                            - (enemyDrawHeight - tileSize);

                    ctx.gc.drawImage(enemyFrames[enemyFrame], epx, epy,
                            enemyDrawWidth, enemyDrawHeight);
                }
            } else if (ent instanceof Killer) {
                int ex = ent.getX(), ey = ent.getY();
                if (ex >= ctx.startX && ex < ctx.endX && ey >= ctx.startY && ey < ctx.endY) {
                    double px = (ex - ctx.cameraX / TILE) * TILE;
                    double py = (ey - ctx.cameraY / TILE) * TILE;
                    ctx.gc.setFill(Color.FIREBRICK);
                    ctx.gc.fillOval(px + 2, py + 2, TILE - 4, TILE - 4);
                }
            }
        }
    }

    //  Walls (bottom / top passes) 

    private void renderWallsBottom(ViewContext ctx, Player player) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        double playerFeetY = computePlayerFeetY(ctx, player);
        int wallExtraH = 16;
        int bottomH = 32;

        for (int y = ctx.startY; y < ctx.endY; y++) {
            for (int x = ctx.startX; x < ctx.endX; x++) {

                Cell c = ctx.board.getCell(y, x);
                if (!c.isWall()) continue;

                double wx = (x - ctx.cameraX / TILE) * TILE;
                double wy = (y - ctx.cameraY / TILE) * TILE;

                double wallTop = wy - ((tileSize + wallExtraH) - TILE);
                double wallH   = tileSize + wallExtraH;
                double wallBaseY = wallTop + wallH;

                if (playerFeetY >= wallBaseY) {
                    Image img = (c.getGround() == Cell.Ground.FOREST)
                            ? tm.environment.forestWall
                            : tm.environment.factoryWall;

                    int baseSrcY = (int) (wallH - bottomH);

                    ctx.gc.drawImage(
                            img,
                            0, baseSrcY,
                            tileSize, bottomH,
                            wx, wallTop + (wallH - bottomH),
                            tileSize, bottomH
                    );
                }
            }
        }
    }

    private void renderWallsTop(ViewContext ctx, Player player) {
        final int TILE = tileSize;
        TileManager tm = TileManager.get();

        double playerFeetY = computePlayerFeetY(ctx, player);
        int wallExtraH = 16;
        int topH = 16;

        for (int y = ctx.startY; y < ctx.endY; y++) {
            for (int x = ctx.startX; x < ctx.endX; x++) {

                Cell c = ctx.board.getCell(y, x);
                if (!c.isWall()) continue;

                double wx = (x - ctx.cameraX / TILE) * TILE;
                double wy = (y - ctx.cameraY / TILE) * TILE;

                double wallTop = wy - ((tileSize + wallExtraH) - TILE);
                double wallH   = tileSize + wallExtraH;
                double wallBaseY = wallTop + wallH;

                Image img = (c.getGround() == Cell.Ground.FOREST)
                        ? tm.environment.forestWall
                        : tm.environment.factoryWall;

                if (playerFeetY < wallBaseY) {
                    ctx.gc.drawImage(img, wx, wallTop, tileSize, wallH);
                } else {
                    ctx.gc.drawImage(
                            img,
                            0, 0,
                            tileSize, topH,
                            wx, wallTop,
                            tileSize, topH
                    );
                }
            }
        }
    }
}

