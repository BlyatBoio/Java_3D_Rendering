public class polygonHandler {
    public static boolean isLineColiding(Polygon polygon, vectorM origin, vectorM direction){

        vectorM nv0 = polygon.v1.copy();
        vectorM nv1 = polygon.v2.copy();
        vectorM nv2 = polygon.v3.copy();

        // compute plane normal
        vectorM e0 = nv0.sub(nv2);
        vectorM e1 = nv1.sub(nv2);
        // no need to normalize
        vectorM pvec = direction.copy().cross(e1);

        //if(det < elipson || abs(det) < elipson) return false;

        float invDet = 1/e0.dot(pvec);

        vectorM tvec = origin.sub(nv2);
        float u = tvec.dot(pvec) * invDet;
        if(u < 0 || u > 1) return false;

        vectorM qvec = tvec.cross(e0);
        float v = direction.dot(qvec) * invDet;
        if(v < 0 || u + v > 1) return false;

        return !(e1.dot(qvec) * invDet < 0); // if t < 0, false, t > 0 true
    }
    public static double getDistToPos(Polygon polygon, vectorM position){
        return Math.sqrt(Math.pow(polygon.centerPos.x - position.x, 2) + Math.pow(polygon.centerPos.y - position.y, 2) + Math.pow(polygon.centerPos.z - position.z, 2));
    }
    public static vectorM getCenterPos(Polygon polygon){
        return new vectorM((polygon.v1.x + polygon.v2.x + polygon.v3.x)/3, (polygon.v1.y + polygon.v2.y + polygon.v3.y)/3, (polygon.v1.z + polygon.v2.z + polygon.v3.z)/3);
    }
}
