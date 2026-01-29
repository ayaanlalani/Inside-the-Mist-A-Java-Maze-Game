package ca.sfu.cmpt276.insidethemist.game;

import java.util.*;

/**
 * A lightweight A* pathfinding helper shared by enemies and other moving entities.
 * It finds a simple tile-by-tile route across the map, using Manhattan distance as a heuristic.
 * The implementation is compact, easy to reuse, and honestly works pretty nicely for grid games.
 */
public final class Pathfinder {

    private Pathfinder() {}

    /**
     * Computes a path from the start coordinates to the target using A*.
     * If a valid route exists, the nodes are returned from start to destination;
     * otherwise, a list containing only the start node is returned as a fallback.
     *
     * @param sx starting x-position
     * @param sy starting y-position
     * @param tx target x-position
     * @param ty target y-position
     * @param board the board used for bounds and walkability checks
     * @return a list of path nodes from start to finish
     */
    public static List<Node> findPath(int sx, int sy, int tx, int ty, Board board) {
        Node start = new Node(sx, sy, null);
        Node target = new Node(tx, ty, null);

        PriorityQueue<Node> openSet = new PriorityQueue<>(
            (a, b) -> Integer.compare(a.g + heuristic(a, target), b.g + heuristic(b, target))
        );

        Set<Node> closedSet = new HashSet<>();

        start.g = 0;
        start.f = heuristic(start, target);
        openSet.add(start);

        while (!openSet.isEmpty()) {
            Node curr = openSet.poll();

            if (curr.x == target.x && curr.y == target.y) {
                return reconstructPath(curr);
            }
            closedSet.add(curr);

            for (Direction dir : Direction.values()) {
                int nx = curr.x + dir.dx;
                int ny = curr.y + dir.dy;

                if (!board.isInBounds(nx, ny) || !board.isWalkable(nx, ny)) continue;

                Node neighbor = new Node(nx, ny, curr);
                if (closedSet.contains(neighbor)) continue;

                neighbor.g = curr.g + 1;
                neighbor.f = neighbor.g + heuristic(neighbor, target);

                boolean foundBetter = false;
                for (Node n : openSet) {
                    if (n.x == neighbor.x && n.y == neighbor.y && n.g <= neighbor.g) {
                        foundBetter = true;
                        break;
                    }
                }

                if (!foundBetter) {
                    openSet.add(neighbor);
                }
            }
        }

        List<Node> path = new ArrayList<>();
        path.add(start);
        return path;
    }

    /**
     * Computes a Manhattan-distance heuristic between two nodes.
     * A* uses this to guess which direction seems “cheaper,” so the search converges faster.
     *
     * @param a first node
     * @param b second node
     * @return the estimated distance between two nodes
     */
    private static int heuristic(Node a, Node b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    /**
     * Rebuilds the final path by following parent pointers all the way back to the start.
     * I always find this part kinda fun, since it’s the moment the algorithm reveals the route it found.
     *
     * @param node the final node in the chain
     * @return the reconstructed path in correct order
     */
    private static List<Node> reconstructPath(Node node) {
        List<Node> path = new ArrayList<>();
        while (node != null) {
            path.add(0, node);
            node = node.parent;
        }
        return path;
    }

    /**
     * A simple node used by the A* algorithm to store cost scores and parent links.
     * It keeps the search tidy without adding too much boilerplate.
     */
    public static class Node {
        public final int x, y;
        public int g, f;
        public Node parent;

        /**
         * Creates a path node at the given tile with a parent reference.
         *
         * @param x the x-position of this node
         * @param y the y-position of this node
         * @param parent the node that led to this one in the search
         */
        public Node(int x, int y, Node parent) {
            this.x = x;
            this.y = y;
            this.parent = parent;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Node)) return false;
            Node n = (Node) o;
            return this.x == n.x && this.y == n.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }
}
