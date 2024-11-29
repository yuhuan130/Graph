//package core;
//
//import tileengine.Tileset;
//
//import java.util.List;
//
//public class Enemy {
//    World world;
//    AStar aStar;
//    Avatar avt;
//    int X;
//    int Y;
//
//    public Enemy(World world, Avatar avt) {
//        this.world = world;
//        aStar = new AStar(world.ourWorld, true);
//        this.avt = avt;
//        spawn();
//    }
//    private void spawn() {
//        Node place  = world.rooms.getLast();
//        X = place.x;
//        Y = place.y;
//        world.ourWorld[X][Y] = Tileset.UNLOCKED_DOOR;
//    }
//
//    public void chase() {
//        List<Node> reds = aStar.aStarPath(X, Y, avt.coOrdX, avt.coOrdY);
//        for (Node red : reds) {
//            world.ourWorld[red.x][red.y] = Tileset.UNLOCKED_DOOR;
//        }
//        Node avatar = reds.getLast();
//        world.ourWorld[avatar.x][avatar.y] = Tileset.AVATAR;
//    }
//}
