public class raycastHandler {
    final static int[] defReturn = new int[3];
    public static int[] cast(Raycast ray, Polygon[] checkPolys){
        for (Polygon checkPoly : checkPolys) {
            if(polygonHandler.isLineColiding(checkPoly, ray.position.copy(), ray.direction.getVector())) return checkPoly.fillColor;
        }
        return defReturn;
    }
    public static void setPosition(Raycast ray, float x, float y, float z){
        ray.position = new vectorM(x, y, z);
    }
    public static void setPosition(Raycast ray, vectorM vector){
        ray.position = vector.copy();
    }
}
