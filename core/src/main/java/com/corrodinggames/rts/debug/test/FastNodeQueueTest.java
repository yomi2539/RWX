package com.corrodinggames.rts.debug.test;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.pathfinding.BucketedNodeQueue;
import com.corrodinggames.rts.gameFramework.pathfinding.FastNodeQueue;
import com.corrodinggames.rts.gameFramework.pathfinding.NodeQueue;
import com.corrodinggames.rts.gameFramework.pathfinding.PathOpenListNode;

/* JADX INFO: renamed from: com.corrodinggames.rts.a.a.k */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/a/a/k.class */
public class FastNodeQueueTest extends Test {
    /* JADX INFO: renamed from: a */
    public PathOpenListNode createTestNode(int i) {
        PathOpenListNode pathOpenListNode = new PathOpenListNode();
        pathOpenListNode.setPosition((short) i, (short) 0);
        pathOpenListNode.calculateScore(0, 0, 0);
        return pathOpenListNode;
    }

    /* JADX INFO: renamed from: a */
    public void runAllTests() {
        GameEngine.log("== Testing FastNodeQueue ==");
        runQueueTest(new FastNodeQueue());
        GameEngine.log("== Testing BucketedNodeQueue ==");
        runQueueTest(new BucketedNodeQueue());
    }

    /* JADX INFO: renamed from: a */
    public void runQueueTest(NodeQueue nodeQueue) {
        PathOpenListNode pathOpenListNodeCreateTestNode = createTestNode(1);
        PathOpenListNode pathOpenListNodeCreateTestNode2 = createTestNode(2);
        PathOpenListNode pathOpenListNodeCreateTestNode3 = createTestNode(3);
        PathOpenListNode pathOpenListNodeCreateTestNode4 = createTestNode(4);
        GameEngine.log("sequential");
        nodeQueue.clear();
        nodeQueue.add(pathOpenListNodeCreateTestNode);
        nodeQueue.add(pathOpenListNodeCreateTestNode2);
        nodeQueue.add(pathOpenListNodeCreateTestNode3);
        nodeQueue.add(pathOpenListNodeCreateTestNode4);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode2);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode3);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode4);
        GameEngine.log("reverse sequence");
        nodeQueue.clear();
        nodeQueue.add(pathOpenListNodeCreateTestNode4);
        nodeQueue.add(pathOpenListNodeCreateTestNode3);
        nodeQueue.add(pathOpenListNodeCreateTestNode2);
        nodeQueue.add(pathOpenListNodeCreateTestNode);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode2);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode3);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode4);
        GameEngine.log("sequential with noise");
        nodeQueue.clear();
        nodeQueue.add(pathOpenListNodeCreateTestNode);
        for (int i = 0; i < 1000; i++) {
            nodeQueue.add(createTestNode(100 + i));
        }
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode);
        nodeQueue.add(pathOpenListNodeCreateTestNode2);
        nodeQueue.add(pathOpenListNodeCreateTestNode3);
        for (int i2 = 0; i2 < 1000; i2++) {
            nodeQueue.add(createTestNode(100 + i2));
        }
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode2);
        nodeQueue.add(pathOpenListNodeCreateTestNode4);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode3);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode4);
        GameEngine.log("reverse sequence with noise");
        nodeQueue.clear();
        nodeQueue.add(pathOpenListNodeCreateTestNode4);
        nodeQueue.add(pathOpenListNodeCreateTestNode3);
        for (int i3 = 0; i3 < 1000; i3++) {
            nodeQueue.add(createTestNode(100 + i3));
        }
        nodeQueue.add(pathOpenListNodeCreateTestNode2);
        for (int i4 = 0; i4 < 1000; i4++) {
            nodeQueue.add(createTestNode(100 + i4));
        }
        nodeQueue.add(pathOpenListNodeCreateTestNode);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode2);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode3);
        Assert.assertEquals(nodeQueue.poll(), pathOpenListNodeCreateTestNode4);
    }
}
