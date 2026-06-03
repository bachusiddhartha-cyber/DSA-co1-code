class AVLNode {
    int key;
    int height;
    boolean deleted;
    AVLNode left, right;

    AVLNode(int key) {
        this.key = key;
        this.height = 1;
        this.deleted = false;
    }
}

class AVLTree {
    AVLNode root;

    int height(AVLNode node) {
        return (node == null) ? 0 : node.height;
    }

    int getBalance(AVLNode node) {
        return (node == null) ? 0 : height(node.left) - height(node.right);
    }

    AVLNode rightRotate(AVLNode y) {
        AVLNode x = y.left;
        AVLNode t2 = x.right;

        x.right = y;
        y.left = t2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return x;
    }

    AVLNode leftRotate(AVLNode x) {
        AVLNode y = x.right;
        AVLNode t2 = y.left;

        y.left = x;
        x.right = t2;

        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        return y;
    }

    AVLNode insert(AVLNode node, int key) {
        if (node == null)
            return new AVLNode(key);

        if (key < node.key)
            node.left = insert(node.left, key);
        else if (key > node.key)
            node.right = insert(node.right, key);
        else
            return node;

        node.height = 1 + Math.max(height(node.left), height(node.right));

        int balance = getBalance(node);

        // LL
        if (balance > 1 && key < node.left.key)
            return rightRotate(node);

        // RR
        if (balance < -1 && key > node.right.key)
            return leftRotate(node);

        // LR
        if (balance > 1 && key > node.left.key) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // RL
        if (balance < -1 && key < node.right.key) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    void insert(int key) {
        root = insert(root, key);
    }

    // Lazy Delete
    void lazyDelete(AVLNode node, int key) {
        if (node == null)
            return;

        if (key < node.key)
            lazyDelete(node.left, key);
        else if (key > node.key)
            lazyDelete(node.right, key);
        else {
            node.deleted = true;
            System.out.println("Post " + key + " marked as tombstone.");
        }
    }

    void lazyDelete(int key) {
        lazyDelete(root, key);
    }

    // Reverse Inorder Traversal (Latest Posts First)
    void topKRecent(AVLNode node, int[] count, int k) {
        if (node == null || count[0] >= k)
            return;

        topKRecent(node.right, count, k);

        if (!node.deleted && count[0] < k) {
            System.out.print(node.key + " ");
            count[0]++;
        }

        topKRecent(node.left, count, k);
    }

    void topKRecent(int k) {
        int[] count = {0};
        topKRecent(root, count, k);
        System.out.println();
    }

    int countNodes(AVLNode node) {
        if (node == null)
            return 0;
        return 1 + countNodes(node.left) + countNodes(node.right);
    }

    int countTombstones(AVLNode node) {
        if (node == null)
            return 0;

        int count = node.deleted ? 1 : 0;

        return count +
               countTombstones(node.left) +
               countTombstones(node.right);
    }
}

public class TikTokAVL {
    public static void main(String[] args) {

        AVLTree tree = new AVLTree();

        int[] posts = {
            50400, 46800, 43200, 39600,
            36000, 32400, 28800, 25200,
            21600, 18000, 14400
        };

        for (int p : posts)
            tree.insert(p);

        // Muted creator posts
        tree.lazyDelete(32400);
        tree.lazyDelete(21600);

        System.out.println("\nTop 5 Recent Active Posts:");
        tree.topKRecent(5);

        int totalNodes = tree.countNodes(tree.root);
        int tombstones = tree.countTombstones(tree.root);
        int activePosts = totalNodes - tombstones;

        double tombstonePercent =
                (tombstones * 100.0) / totalNodes;

        double latencyMultiplier =
                (double) totalNodes / activePosts;

        System.out.println("\nStatistics");
        System.out.println("----------");
        System.out.println("Total Posts      : " + totalNodes);
        System.out.println("Active Posts     : " + activePosts);
        System.out.println("Tombstones       : " + tombstones);

        System.out.printf("Tombstone %%      : %.2f%%\n",
                tombstonePercent);

        System.out.printf("Latency Factor   : %.2f x\n",
                latencyMultiplier);

        if (tombstonePercent >= 10)
            System.out.println("Compaction Recommended");
        else
            System.out.println("Compaction Not Required");
    }
}