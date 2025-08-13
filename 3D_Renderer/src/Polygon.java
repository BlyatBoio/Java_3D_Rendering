
import java.util.Random;

public class Polygon {
    vectorM v1;
    vectorM v2;
    vectorM v3;

    vectorM centerPos;

    int[] fillColor = new int[3];
    
    public Polygon(vectorM vertex1, vectorM vertex2, vectorM vertex3, boolean doInversion){
        v1 = vertex1;
        v2 = vertex2;
        v3 = vertex3;

        if(doInversion){v1 = vertex3; v3 = vertex1;}

        centerPos = polygonHandler.getCenterPos(this);
        
        Random r = new Random();

        fillColor[0] = r.nextInt(0, 360);
        fillColor[1] = r.nextInt(0, 100);
        fillColor[2] = r.nextInt(0, 100);
    }
 }
