import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class modelLoader {
    public static Polygon[] loadModel(String filepath, float scale){
        System.out.println("Attempted To Load File at Path: " + filepath);

        Path newFilePath = Paths.get(filepath);

        try{
            byte[] allBytes = Files.readAllBytes(newFilePath);

            DataInputStream in = new DataInputStream(new ByteArrayInputStream(allBytes));
            byte[] header = new byte[80];
            in.read(header);
            // get number triangles (not really needed)
            // WARNING: STL FILES ARE SMALL-ENDIAN
            int numberTriangles = Integer.reverseBytes(in.readInt());
            Polygon[] polys = new Polygon[numberTriangles];
            // read triangles
            int index = 0;
            while(in.available() > 0 ){
                float[] nvec = new float[3];
                for(int i = 0; i < nvec.length; i++){
                    nvec[i] = Float.intBitsToFloat(Integer.reverseBytes(in.readInt()));
                }
                vectorM[] vertices = new vectorM[3];
                for (int v = 0; v < vertices.length; v++) {
                    float[] vals = new float[3];
                    for (int d = 0; d < vals.length; d++) {
                        vals[d] = Float.intBitsToFloat(Integer.reverseBytes(in.readInt()));
                    }
                    vertices[v] = new vectorM(vals[0] * scale, vals[1] * scale, vals[2] * scale);
                }
                in.readShort(); // not used (yet)
                polys[index] = new Polygon(vertices[0], vertices[1], vertices[2], false);
                index ++;
            }
            return polys;
        } catch(IOException e){

        }
        return new Polygon[0];
    }
}
