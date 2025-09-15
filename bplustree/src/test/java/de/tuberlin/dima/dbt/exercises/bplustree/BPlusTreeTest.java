package de.tuberlin.dima.dbt.exercises.bplustree;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import static de.tuberlin.dima.dbt.grading.bplustree.BPlusTreeMatcher.isTree;
import static de.tuberlin.dima.dbt.exercises.bplustree.BPlusTreeUtilities.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.junit.Assert.assertThat;

public class BPlusTreeTest {

    // fail each test after 1 second
    @Rule
    public Timeout globalTimeout = new Timeout(1000);

    private BPlusTree tree;

    ///// Lookup tests

    @Test
    public void findKeyInLeaf() {
        // given
        tree = newTree(newLeaf(keys(1, 2, 3), values("a", "b", "c")));
        // when
        String value = tree.lookup(2);
        // then
        assertThat(value, is("b"));
    }

    @Test
    public void findNoKeyInLeaf() {
        // given
        tree = newTree(newLeaf(keys(1, 3), values("a", "c")));
        // when
        String value = tree.lookup(2);
        // then
        assertThat(value, is(nullValue()));
    }

    @Test
    public void findKeyInChild() {
        // given
        tree = newTree(newNode(keys(3),
                               nodes(newLeaf(keys(1, 2), values("a", "b")),
                                     newLeaf(keys(3, 4), values("c", "d")))));
        // when
        String value = tree.lookup(1);
        // then
        assertThat(value, is("a"));
    }

    @Test
    public void findNoKeyInChild() {
        // given
        tree = newTree(newNode(keys(3),
                               nodes(newLeaf(keys(1, 3), values("a", "c")),
                                     newLeaf(keys(5, 7), values("e", "g")))));
        // when
        String value = tree.lookup(6);
        // then
        assertThat(value, is(nullValue()));
    }

    ///// Insertion tests

    @Test
    public void insertIntoLeaf() {
        // given
        tree = newTree(newLeaf(keys(1, 3), values("a", "c")));
        // when
        tree.insert(2, "b");
        // then
        assertThat(tree, isTree(
                newTree(newLeaf(keys(1, 2, 3), values("a", "b", "c")))));
    }

    @Test
    public void splitLeafs() {
        // given
        tree = newTree(newNode(keys(3),
                               nodes(newLeaf(keys(1, 2), values("a", "b")),
                                     newLeaf(keys(3, 4, 5, 6),
                                             values("c", "d", "e", "f")))));
        // when
        tree.insert(7, "g");
        // then
        assertThat(tree, isTree(newTree(newNode(
                keys(3, 5),
                nodes(newLeaf(keys(1, 2), values("a", "b")),
                      newLeaf(keys(3, 4), values("c", "d")),
                      newLeaf(keys(5, 6, 7), values("e", "f", "g")))))));
    }

    ///// Deletion tests

    @Test
    public void deleteFromLeaf() {
        // given
        tree = newTree(newLeaf(keys(1, 2, 3), values("a", "b", "c")));
        // when
        String value = tree.delete(2);
        // then
        assertThat(value, is("b"));
        assertThat(tree, isTree(
                newTree(newLeaf(keys(1, 3), values("a", "c")))));
    }

    @Test
    public void deleteFromChild() {
        // given
        tree = newTree(newNode(
                keys(4), nodes(newLeaf(keys(1, 2, 3), values("a", "b", "c")),
                               newLeaf(keys(4, 5), values("d", "e")))));
        // when
        String value = tree.delete(1);
        // then
        assertThat(value, is("a"));
        assertThat(tree, isTree(newTree(newNode(
                keys(4), nodes(newLeaf(keys(2, 3), values("b", "c")),
                               newLeaf(keys(4, 5), values("d", "e")))))));
    }

    @Test
    public void deleteFromChildStealFromSibling() {
        // given
        tree = newTree(newNode(
                keys(3), nodes(newLeaf(keys(1, 2), values("a", "b")),
                               newLeaf(keys(3, 4, 5), values("c", "d", "e")))));
        // when
        String value = tree.delete(1);
        // then
        assertThat(value, is("a"));
        assertThat(tree, isTree(newTree(newNode(
                keys(4), nodes(newLeaf(keys(2, 3), values("b", "c")),
                               newLeaf(keys(4, 5), values("d", "e")))))));

    }

    @Test
    public void deleteFromChildStealFromLeftSibling() {
        // given
        tree = newTree(newNode(
                keys(4), nodes(newLeaf(keys(1, 2, 3), values("a", "b", "c")),
                        newLeaf(keys(4, 5), values("d", "e")))));
        // when
        String value = tree.delete(4);
        // then
        assertThat(value, is("d"));
        assertThat(tree, isTree(newTree(newNode(
                keys(3), nodes(newLeaf(keys(1, 2), values("a", "b")),
                        newLeaf(keys(3, 5), values("c", "e")))))));

    }

    @Test
    public void deleteFromChildMergeWithSibling() {
        // given
        tree = newTree(newNode(keys(3, 5),
                               nodes(newLeaf(keys(1, 2), values("a", "b")),
                                     newLeaf(keys(3, 4), values("c", "d")),
                                     newLeaf(keys(5, 6), values("e", "f")))));
        // when
        String value = tree.delete(2);
        // then
        assertThat(value, is("b"));
        assertThat(tree, isTree(newTree(newNode(
                keys(5), nodes(newLeaf(keys(1, 3, 4), values("a", "c", "d")),
                               newLeaf(keys(5, 6), values("e", "f")))))));
    }

    @Test
    public void deleteFromChildMergeWithRightSibling() {
        // given
        tree = newTree(newNode(keys(3, 5),
                nodes(newLeaf(keys(1, 2), values("a", "b")),
                        newLeaf(keys(3, 4), values("c", "d")),
                        newLeaf(keys(5, 6), values("e", "f")))));
        // when
        String value = tree.delete(3);
        // then
        assertThat(value, is("c"));
        assertThat(tree, isTree(newTree(newNode(
                keys(3), nodes(newLeaf(keys(1, 2), values("a", "b")),
                        newLeaf(keys(4, 5, 6), values("d", "e", "f")))))));
    }

    @Test
    public void deleteFromChildMergeWithLeftSibling() {
        // given
        tree = newTree(newNode(keys(3, 5),
                nodes(newLeaf(keys(1, 2), values("a", "b")),
                        newLeaf(keys(3, 4), values("c", "d")),
                        newLeaf(keys(5, 6), values("e", "f")))));
        // when
        String value = tree.delete(5);
        // then
        assertThat(value, is("e"));
        assertThat(tree, isTree(newTree(newNode(
                keys(3), nodes(newLeaf(keys(1, 2), values("a", "b")),
                        newLeaf(keys(3, 4, 6), values("c", "d", "f")))))));
    }

    // MY TESTS
    // START
    @Test
    public void insertSplitLeavesFullRoot() {
        // given
        tree = newTree(
                newNode(
                        keys(119, 143, 166, 178),
                        nodes(
                                newLeaf(keys(104, 117), values("dmi", "JOe")),
                                newLeaf(keys(119, 134), values("Iqb", "Oap")),
                                newLeaf(keys(143, 155), values("JJY", "EZW")),
                                newLeaf(keys(166, 174), values("itj", "TGc")),
                                newLeaf(keys(178, 188, 201, 214), values("AqR", "mNg", "rJG", "pao"))
                        )
                )
        );
        // when
        tree.insert(223, "msw");
        // then
        assertThat(tree, isTree(newTree(newNode(
                keys(166),
                nodes(
                        newNode(
                                keys(119, 143),
                                nodes(
                                        newLeaf(keys(104, 117), values("dmi", "JOe")),
                                        newLeaf(keys(119, 134), values("Iqb", "Oap")),
                                        newLeaf(keys(143, 155), values("JJY", "EZW"))
                                )
                        ),
                        newNode(
                                keys(178, 201),
                                nodes(
                                        newLeaf(keys(166, 174), values("itj", "TGc")),
                                        newLeaf(keys(178, 188), values("AqR", "mNg")),
                                        newLeaf(keys(201, 214, 223), values("rJG", "pao", "msw"))
                                )
                        )
                )
        ))));

    }

    @Test
    public void insertionCapacitySixChangeTreeHeightFromTwoToThree() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        tree.insert(28, "ZZZ");
        // then
        assertThat(tree, isTree(newTree(newNode(
                keys(25),
                nodes(
                        newNode(
                                keys(7, 13, 19),
                                nodes(
                                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6)
                                ), 6),
                        newNode(
                                keys(29, 37, 43),
                                nodes(
                                        newLeaf(keys(25, 27, 28), values("mmm", "nnn", "ZZZ"), 6),
                                        newLeaf(keys(29, 31, 33, 35), values("ooo", "ppp", "qqq", "rrr"), 6),
                                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                                ), 6
                        )
                ),6), 6)));
    }

    @Test
    public void insertionCapacitySixChangeTreeHeightFromOneToTwoA() {
        // given
        tree = newTree(newLeaf(
                keys(7, 13, 19, 25, 37, 43),
                values("aaa", "bbb", "ccc", "ddd", "eee", "fff"), 6), 6);
        // when
        tree.insert(5, "GGG");
        // then
        assertThat(tree, isTree(newTree(newNode(
                keys(19),
                nodes(
                    newLeaf(keys(5, 7, 13),values("GGG", "aaa", "bbb"), 6),
                    newLeaf(keys(19, 25, 37, 43), values("ccc", "ddd", "eee", "fff"), 6)
                )
                , 6), 6)
            )
        );
    }

    @Test
    public void insertionCapacitySixChangeTreeHeightFromOneToTwoB() {
        // given
        tree = newTree(newLeaf(
                keys(7, 13, 19, 25, 37, 43),
                values("aaa", "bbb", "ccc", "ddd", "eee", "fff"), 6), 6);
        // when
        tree.insert(45, "GGG");
        // then
        assertThat(tree, isTree(newTree(newNode(
                        keys(25),
                        nodes(
                                newLeaf(keys(7, 13, 19),values("aaa", "bbb", "ccc"), 6),
                                newLeaf(keys(25, 37, 43, 45), values("ddd", "eee", "fff", "GGG"), 6)
                        )
                        , 6), 6)
                )
        );
    }

    @Test
    public void insertionCapacitySixChangeTreeHeightFromOneToTwoC() {
        // given
        tree = newTree(newLeaf(
                keys(7, 13, 19, 25, 37, 43),
                values("aaa", "bbb", "ccc", "ddd", "eee", "fff"), 6), 6);
        // when
        tree.insert(21, "GGG");
        // then
        assertThat(tree, isTree(newTree(newNode(
                        keys(21),
                        nodes(
                                newLeaf(keys(7, 13, 19),values("aaa", "bbb", "ccc"), 6),
                                newLeaf(keys(21, 25, 37, 43), values("GGG", "ddd", "eee", "fff"), 6)
                        )
                        , 6), 6)
                )
        );
    }

    @Test
    public void deletionCapacitySixChangeTreeHeightFromTwoToOneA() {
        // given
        tree = newTree(newNode(keys(19), nodes(
                newLeaf(keys(5, 7, 13), values("aaa", "bbb", "ccc"), 6),
                newLeaf(keys(19, 25, 37, 43), values("ddd", "eee", "fff", "ggg"), 6)
        ), 6), 6);
        // when
        String res = tree.delete(19);
        // then
        assertThat(res, is("ddd"));
        assertThat(tree, isTree(newTree(newNode(keys(19),
                nodes(
                        newLeaf(keys(5, 7 ,13), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(25, 37, 43), values("eee", "fff", "ggg"), 6)
                ), 6), 6)));

        // when
        String val = tree.delete(37);
        // then
        assertThat(val, is("fff"));
        assertThat(tree, isTree(newTree(newLeaf(
                keys(5, 7, 13, 25, 43),
                values("aaa", "bbb", "ccc", "eee", "ggg"),
                6), 6)));
    }

    @Test
    public void insertionCapacityTwoChangeTreeHeightFromOneToTwo() {
        // given
        tree = newTree(newLeaf(keys(6, 8), values("aaa", "bbb"), 2), 2);
        // when
        tree.insert(7, "XXX");
        // then
        assertThat(tree, isTree(newTree(newNode(
                keys(7), nodes(
                        newLeaf(keys(6), values("aaa"), 2),
                        newLeaf(keys(7, 8), values("XXX", "bbb"), 2)
                ), 2
        ), 2)));
    }


    @Test
    public void insertionCapacityTwoChangeTreeHeightFromTwoToThree() {
        // given
        tree = newTree(newNode(keys(6, 10), nodes(
                        newLeaf(keys(2, 4), values("aaa", "bbb"), 2),
                        newLeaf(keys(6, 8), values("ccc", "ddd"), 2),
                        newLeaf(keys(10, 12), values("eee", "fff"), 2)
                ), 2), 2);
        // when
        tree.insert(7, "XXX");
        // then
        assertThat(tree, isTree(newTree(newNode(keys(7), nodes(
                newNode(keys(6), nodes(
                        newLeaf(keys(2, 4), values("aaa", "bbb"), 2),
                        newLeaf(keys(6), values("ccc"), 2)
                ), 2),
                newNode(keys(10), nodes(
                        newLeaf(keys(7, 8), values("XXX", "ddd"), 2),
                        newLeaf(keys(10, 12), values("eee", "fff"), 2)
                ), 2)
        ), 2), 2)));
    }

    @Test
    public void insertionCapacityTwoChangeTreeHeightFromThreeToFour() {
        // given
        tree = newTree(newNode(keys(10, 16), nodes(
                newNode(keys(6, 8), nodes(
                        newLeaf(keys(2, 4), values("aaa", "bbb"), 2),
                        newLeaf(keys(6), values("ccc"), 2),
                        newLeaf(keys(8), values("ddd"), 2)
                ), 2),
                newNode(keys(12 ,14), nodes(
                        newLeaf(keys(10), values("eee"), 2),
                        newLeaf(keys(12), values("fff"), 2),
                        newLeaf(keys(14), values("ggg"), 2)
                ), 2),
                newNode(keys(18, 20), nodes(
                        newLeaf(keys(16), values("hhh"), 2),
                        newLeaf(keys(18), values("iii"), 2),
                        newLeaf(keys(20, 22), values("jjj", "kkk"), 2)
                ), 2)
        ), 2), 2);
        // when
        tree.insert(3, "XXX");
        // then
        assertThat(tree, isTree(newTree(newNode(keys(10), nodes(
                newNode(keys(6), nodes(
                        newNode(keys(3), nodes(
                                newLeaf(keys(2), values("aaa"), 2),
                                newLeaf(keys(3, 4), values("XXX", "bbb"), 2)
                        ), 2),
                        newNode(keys(8), nodes(
                                newLeaf(keys(6), values("ccc"), 2),
                                newLeaf(keys(8), values("ddd"), 2)
                        ), 2)
                ), 2),
                newNode(keys(16), nodes(
                        newNode(keys(12, 14), nodes(
                                newLeaf(keys(10), values("eee"), 2),
                                newLeaf(keys(12), values("fff"), 2),
                                newLeaf(keys(14), values("ggg"), 2)
                        ), 2),
                        newNode(keys(18, 20), nodes(
                                newLeaf(keys(16), values("hhh"), 2),
                                newLeaf(keys(18), values("iii"), 2),
                                newLeaf(keys(20, 22), values("jjj", "kkk"), 2)
                        ), 2)
                ), 2)
        ), 2), 2)));
    }

    @Test
    public void deleteCapacitySixStealFromLeftSiblingMiddle() {
        // given
        tree = newTree(newNode(
                keys(25),
                nodes(
                        newNode(
                                keys(7, 13, 19),
                                nodes(
                                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6)
                                ), 6),
                        newNode(
                                keys(29, 37, 43),
                                nodes(
                                        newLeaf(keys(25, 27, 28), values("mmm", "nnn", "ZZZ"), 6),
                                        newLeaf(keys(29, 31, 33, 35), values("ooo", "ppp", "qqq", "rrr"), 6),
                                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                                ), 6
                        )
                ),6), 6);
        // when
        String val = tree.delete(37);
        // then
        assertThat(val, is("sss"));
        assertThat(tree, isTree(newTree(newNode(
                keys(25),
                nodes(
                        newNode(
                                keys(7, 13, 19),
                                nodes(
                                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6)
                                ), 6),
                        newNode(
                                keys(29, 35, 43),
                                nodes(
                                        newLeaf(keys(25, 27, 28), values("mmm", "nnn", "ZZZ"), 6),
                                        newLeaf(keys(29, 31, 33), values("ooo", "ppp", "qqq"), 6),
                                        newLeaf(keys(35, 39, 41), values("rrr", "ttt", "uuu"), 6),
                                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                                ), 6
                        )
                ),6), 6)));
    }

    @Test
    public void deleteCapacitySixStealFromRightSiblingMiddle() {
        // given
        tree = newTree(newNode(
                keys(25),
                nodes(
                        newNode(
                                keys(7, 13, 19),
                                nodes(
                                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6)
                                ), 6),
                        newNode(
                                keys(29, 37, 43),
                                nodes(
                                        newLeaf(keys(25, 27, 28), values("mmm", "nnn", "ZZZ"), 6),
                                        newLeaf(keys(29, 31, 33), values("ooo", "ppp", "qqq"), 6),
                                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                                        newLeaf(keys(43, 45, 47, 49), values("vvv", "www", "xxx", "yyy"), 6)
                                ), 6
                        )
                ),6), 6);
        // when
        String val = tree.delete(39);
        // then
        assertThat(val, is("ttt"));
        assertThat(tree, isTree(tree = newTree(newNode(
                keys(25),
                nodes(
                        newNode(
                                keys(7, 13, 19),
                                nodes(
                                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6)
                                ), 6),
                        newNode(
                                keys(29, 37, 45),
                                nodes(
                                        newLeaf(keys(25, 27, 28), values("mmm", "nnn", "ZZZ"), 6),
                                        newLeaf(keys(29, 31, 33), values("ooo", "ppp", "qqq"), 6),
                                        newLeaf(keys(37, 41, 43), values("sss", "uuu", "vvv"), 6),
                                        newLeaf(keys(45, 47, 49), values("www", "xxx", "yyy"), 6)
                                ), 6
                        )
                ),6), 6)));
    }

    @Test
    public void deleteCapacitySixMergeWithRightSiblingMiddle() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        String val = tree.delete(7);
        // then
        assertThat(val, is("ddd"));
        assertThat(tree, isTree(newTree(newNode(
                keys(7, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(9, 11, 13, 15, 17), values("eee", "fff", "ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6)));
    }

    @Test
    public void deleteCapacitySixMergeWithLeftSiblingRight() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        String val = tree.delete(43);
        // then
        assertThat(val, is("vvv"));
        assertThat(tree, isTree(newTree(newNode(
                keys(7, 13, 19, 25, 37),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 45, 47), values("sss", "ttt", "uuu", "www", "xxx"), 6)
                ), 6
        ), 6)));
    }

    @Test
    public void deleteCapacitySixMergeWithRightSiblingLeft() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        String val = tree.delete(5);
        // then
        assertThat(val, is("ccc"));
        assertThat(tree, isTree(newTree(newNode(
                keys(13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 7, 9, 11), values("aaa", "bbb", "ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)                ), 6
        ), 6)));
    }

    @Test
    public void deleteCapacitySixStealFromRightSiblingLeft() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11, 12), values("ddd", "eee", "fff", "XXX"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        String val = tree.delete(5);
        // then
        assertThat(val, is("ccc"));
        assertThat(tree, isTree(newTree(newNode(
                keys(9, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 7), values("aaa", "bbb", "ddd"), 6),
                        newLeaf(keys(9, 11, 12), values("eee", "fff", "XXX"), 6),                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)                ), 6
        ), 6)));
    }

    @Test
    public void deleteCapacitySixStealFromLeftSiblingRight() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 42), values("sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        String val = tree.delete(47);
        // then
        assertThat(val, is("xxx"));
        assertThat(tree, isTree(newTree(newNode(
                keys(7, 13, 19, 25, 37, 42),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41), values("sss", "ttt", "uuu"), 6),
                        newLeaf(keys(42, 43, 45), values("XXX", "vvv", "www"), 6)                ), 6
        ), 6)));
    }

    @Test
    public void deleteFromRootMakesTreeEmpty() {
        // given
        tree = newTree(newLeaf(keys(5), values("eee"), 6), 6);
        // when
        String val = tree.delete(5);
        // then
        assertThat(val, is("eee"));
        assertThat(tree, isTree(newTree(newLeaf(keys(), values(), 6), 6)));
    }

    @Test
    public void deleteFromEmptyRoot() {
        // given
        tree = newTree(newLeaf(keys(), values(), 6), 6);
        // when
        String val = tree.delete(5);
        // then
        assertThat(val == null, is(true));
        assertThat(tree, isTree(newTree(newLeaf(keys(), values(), 6), 6)));
    }

    @Test
    public void insertDuplicateKeyValueOverwritten() {
        // given
        tree = newTree(newLeaf(keys(1, 2, 3), values("aaa", "bbb", "ccc"), 6), 6);
        // when
        tree.insert(2, "ddd");
        // then
        assertThat(tree, isTree(newTree(newLeaf(keys(1, 2, 3), values("aaa", "ddd", "ccc"), 6))));
    }

    @Test
    public void insertionCapacitySixEnoughRoomInLeafA() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 42), values("sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        tree.insert(20, "QQQ");
        // then
        assertThat(tree, isTree(newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 20, 21, 23), values("jjj", "QQQ", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 42), values("sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6)));
    }

    @Test
    public void insertionCapacitySixEnoughRoomInLeafB() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 42), values("sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        tree.insert(18, "QQQ");
        // then
        assertThat(tree, isTree(newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17, 18), values("ggg", "hhh", "iii", "QQQ"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 42), values("sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6)));
    }

    @Test
    public void lookupCapacitySix() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 42), values("sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        String val1 = tree.lookup(18);
        String val2 = tree.lookup(19);
        String val3 = tree.lookup(31);
        // then
        assertThat(val1 == null, is(true));
        assertThat(val2, is("jjj"));
        assertThat(val3, is("ppp"));
    }

    @Test
    public void lookupCapacityTwo() {
        // given
        tree = newTree(newNode(keys(6, 10), nodes(
                newLeaf(keys(2, 4), values("aaa", "bbb"), 2),
                newLeaf(keys(6, 8), values("ccc", "ddd"), 2),
                newLeaf(keys(10, 12), values("eee", "fff"), 2)
        ), 2), 2);
        // when
        String val1 = tree.lookup(11);
        String val2 = tree.lookup(4);
        String val3 = tree.lookup(10);
        // then
        assertThat(val1 == null, is(true));
        assertThat(val2, is("bbb"));
        assertThat(val3, is("eee"));
    }

    @Test
    public void multipleOperationsCapacitySixA() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 42), values("sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        String val1 = tree.delete(37);
        tree.insert(40, "QQQ");
        String val2 = tree.delete(42);
        String val3 = tree.delete(41);
        tree.insert(26, "VVV");
        String val4 = tree.delete(25);
        tree.insert(30, "ZZZ");
        // then
        assertThat(val1, is("sss"));
        assertThat(val2, is("XXX"));
        assertThat(val3, is("uuu"));
        assertThat(val4, is("mmm"));
        assertThat(tree, isTree(newTree(newNode(
                keys(7, 13, 19, 25, 35, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(26, 27, 29, 30, 31, 33), values("VVV", "nnn", "ooo", "ZZZ", "ppp", "qqq"), 6),
                        newLeaf(keys(35, 39, 40), values("rrr", "ttt", "QQQ"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6)));
    }

    @Test
    public void multipleOperationsCapacitySixB() {
        // given
        tree = newTree(newNode(
                keys(7, 13, 19, 25, 37, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(25, 27, 29, 31, 33, 35), values("mmm", "nnn", "ooo", "ppp", "qqq", "rrr"), 6),
                        newLeaf(keys(37, 39, 41, 42), values("sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6);
        // when
        String val1 = tree.delete(25);
        String val2 = tree.delete(27);
        String val3 = tree.delete(29);
        String val4 = tree.delete(31);
        String val5 = tree.delete(33);
        tree.insert(30, "ZZZ");
        // then
        assertThat(val1, is("mmm"));
        assertThat(val2, is("nnn"));
        assertThat(val3, is("ooo"));
        assertThat(val4, is("ppp"));
        assertThat(val5, is("qqq"));
        assertThat(tree, isTree(newTree(newNode(
                keys(7, 13, 19, 25, 43),
                nodes(
                        newLeaf(keys(1, 3, 5), values("aaa", "bbb", "ccc"), 6),
                        newLeaf(keys(7, 9, 11), values("ddd", "eee", "fff"), 6),
                        newLeaf(keys(13, 15, 17), values("ggg", "hhh", "iii"), 6),
                        newLeaf(keys(19, 21, 23), values("jjj", "kkk", "lll"), 6),
                        newLeaf(keys(30, 35, 37, 39, 41, 42), values("ZZZ", "rrr", "sss", "ttt", "uuu", "XXX"), 6),
                        newLeaf(keys(43, 45, 47), values("vvv", "www", "xxx"), 6)
                ), 6
        ), 6)));
    }

    @Test
    public void deleteCapacityTwoChangesPropagatedUpwards() {
        // given
        tree = newTree(newNode(keys(6, 10), nodes(
                newLeaf(keys(2, 4), values("aaa", "bbb"), 2),
                newLeaf(keys(6, 8), values("ccc", "ddd"), 2),
                newLeaf(keys(10, 12), values("eee", "fff"), 2)
        ), 2), 2);
        // when
        String val = tree.delete(6);
        // then
        assertThat(val, is("ccc"));
        assertThat(tree, isTree(newTree(newNode(keys(6, 10), nodes(
                newLeaf(keys(2, 4), values("aaa", "bbb"), 2),
                newLeaf(keys(8), values("ddd"), 2),
                newLeaf(keys(10, 12), values("eee", "fff"), 2)
        ), 2), 2)));
    }

    @Test
    public void deleteCapacityTwoWhenTreeHeightLargerThanTwo() {
        // given
        tree = newTree(newNode(keys(10, 16), nodes(
                newNode(keys(6, 8), nodes(
                        newLeaf(keys(2, 4), values("aaa", "bbb"), 2),
                        newLeaf(keys(6), values("ccc"), 2),
                        newLeaf(keys(8), values("ddd"), 2)
                ), 2),
                newNode(keys(12 ,14), nodes(
                        newLeaf(keys(10), values("eee"), 2),
                        newLeaf(keys(12), values("fff"), 2),
                        newLeaf(keys(14), values("ggg"), 2)
                ), 2),
                newNode(keys(18, 20), nodes(
                        newLeaf(keys(16), values("hhh"), 2),
                        newLeaf(keys(18), values("iii"), 2),
                        newLeaf(keys(20, 22), values("jjj", "kkk"), 2)
                ), 2)
        ), 2), 2);
        // when
        String val = tree.delete(20);
        // then
        assertThat(val, is("jjj"));
        assertThat(tree, isTree(newTree(newNode(keys(10, 16), nodes(
                newNode(keys(6, 8), nodes(
                        newLeaf(keys(2, 4), values("aaa", "bbb"), 2),
                        newLeaf(keys(6), values("ccc"), 2),
                        newLeaf(keys(8), values("ddd"), 2)
                ), 2),
                newNode(keys(12 ,14), nodes(
                        newLeaf(keys(10), values("eee"), 2),
                        newLeaf(keys(12), values("fff"), 2),
                        newLeaf(keys(14), values("ggg"), 2)
                ), 2),
                newNode(keys(18, 20), nodes(
                        newLeaf(keys(16), values("hhh"), 2),
                        newLeaf(keys(18), values("iii"), 2),
                        newLeaf(keys(22), values("kkk"), 2)
                ), 2)
        ), 2), 2)));
    }

    @Test
    public void deleteDIMAtestA() {
        // given
        tree = newTree(newNode(keys(122, 143), nodes(
                newLeaf(keys(104, 112), values("aaa", "bbb")),
                newLeaf(keys(122, 129), values("ccc", "ddd")),
                newLeaf(keys(143, 153), values("eee", "fff"))
        )));
        // when
        String val = tree.delete(122);
        // then
        assertThat(val, is("ccc"));
        assertThat(tree, isTree(newTree(newNode(keys(122), nodes(
                newLeaf(keys(104, 112), values("aaa", "bbb")),
                newLeaf(keys(129, 143, 153), values("ddd", "eee", "fff"))
        )))));
    }

    @Test
    public void deleteDIMAtestB() {
        // given
        tree = newTree(newNode(keys(122, 143), nodes(
                newLeaf(keys(104, 112), values("aaa", "bbb")),
                newLeaf(keys(122, 129), values("ccc", "ddd")),
                newLeaf(keys(143, 153), values("eee", "fff"))
        )));
        // when
        String val = tree.delete(104);
        // then
        assertThat(val, is("aaa"));
        assertThat(tree, isTree(newTree(newNode(keys(143), nodes(
                newLeaf(keys(112, 122, 129), values("bbb", "ccc", "ddd")),
                newLeaf(keys(143, 153), values("eee", "fff"))
        )))));
    }

//    @Test
//    public void deleteCapacityTwoChangesTreeHeightFromThreeToTwo() {
//        // given
//        tree = newTree(newNode(keys(7), nodes(
//                newNode(keys(6), nodes(
//                        newLeaf(keys(2), values("aaa"), 2),
//                        newLeaf(keys(6), values("ccc"), 2)
//                ), 2),
//                newNode(keys(10), nodes(
//                        newLeaf(keys(7, 8), values("XXX", "ddd"), 2),
//                        newLeaf(keys(10, 12), values("eee", "fff"), 2)
//                ), 2)
//        ), 2), 2);
//        // when
//        String val = tree.delete(6);
//        // then
//        assertThat(val, is("ccc"));
//        assertThat(tree, isTree(newTree(newNode(keys(7, 10), nodes(
//                newLeaf(keys(2), values("aaa"), 2),
//                newLeaf(keys(7, 8), values("XXX", "ddd"), 2),
//                newLeaf(keys(10, 12), values("eee", "fff"), 2)
//        ), 2), 2)));
//    }
}
