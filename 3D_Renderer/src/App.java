import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class App {
    int updatePeriod = 32;
    int screenWidth = 1800;
    int screenHeight = 800;
    boolean doLoop = false;
    Polygon[] allPolygons = new Polygon[0];
    newKeylistener k = new newKeylistener();
    newMouseListener m = new newMouseListener();
    Camera camera = new Camera(k, screenWidth, screenHeight);
    JFrame j = new JFrame();
    JPanel p = new JPanel();
    //Draw draw = new Draw();
    pixelPainter painter = new pixelPainter(screenWidth, screenHeight);

    public void main(String[] args) throws Exception {
        //addToPolygons(modelLoader.loadModel("assets/untitled.stl", 1));
        createCube(-100, -100, -100, 200, 200, 200);
        //createCube(10, -10, 0, 20, 10, 50);
        for(int i = 0; i < 20; i ++){
            //createRandomCube();
        }
        j = initFrame(j);
        j.add(p);
        j.add(painter);
        
        camera.updateScreen(painter, orderPolygons(allPolygons));
        painter.repaint();
        if(doLoop){
            Timer time = new Timer();
            TimerTask task = new TimerTask(){
                @Override
                public void run(){
                    update(painter);
                }
            };
            time.scheduleAtFixedRate(task, 0, updatePeriod);
        }
    }
    public void update(pixelPainter painter){
        if(camera.control(m.getMovedX(), m.getMovedY())){
            camera.updateScreen(painter, orderPolygons(allPolygons));
            painter.repaint();
        }
    }
    public JFrame initFrame(JFrame j){
        j.setSize(screenWidth, screenHeight);
		j.setBackground(Color.gray);
        k.addSelf(j);
        m.addSelf(j);

        // set icon image
        try {
            File imageFile = new File("assets/Capture.PNG");
            BufferedImage image = ImageIO.read(imageFile);
            j.setIconImage(image);
        } catch (IOException e) {
        }   
        j.setVisible(true);
        return j;
    }
    public int[] getScreenSize(){
        int[] vals = new int[2];
        vals[0] = screenWidth;
        vals[1] = screenHeight;
        return vals;
    }
    public void createFace(vectorM c1, vectorM c2, vectorM c3, vectorM c4, boolean isInverted){
        Polygon[] newArr = Arrays.copyOf(allPolygons, allPolygons.length + 2);
        if(isInverted){
            newArr[allPolygons.length] = new Polygon(c3, c2, c1, false);
            newArr[allPolygons.length+1] = new Polygon(c4, c3, c1, false);
        }
        else{
            newArr[allPolygons.length] = new Polygon(c1, c2, c3, false);
            newArr[allPolygons.length+1] = new Polygon(c1, c3, c4, false);
        } 
        allPolygons = newArr;
    }
    public void createCube(float x, float y, float z, float w, float h, float l){
        // x, y, z = top left back

        // "Back Face"
        vectorM c1 = new vectorM(x, y, z);
        vectorM c2 = new vectorM(x+w, y, z);
        vectorM c3 = new vectorM(x+w, y+h, z);
        vectorM c4 = new vectorM(x, y+h, z);

        // "Front Face"
        vectorM c5 = new vectorM(x, y, z+l);
        vectorM c6 = new vectorM(x+w, y, z+l);
        vectorM c7 = new vectorM(x+w, y+h, z+l);
        vectorM c8 = new vectorM(x, y+h, z+l);
    
        createFace(c1, c2, c3, c4, true);
        createFace(c1, c5, c8, c4, false);
        createFace(c5, c6, c7, c8, false);
        createFace(c6, c2, c3, c7, false);
        createFace(c1, c2, c6, c5, false);
        createFace(c4, c3, c7, c8, true);
    }
    public void createRandomCube(){
        Random r = new Random();
        createCube(r.nextFloat(-100, 100), r.nextFloat(-100, 100), r.nextFloat(-100, 100), r.nextFloat(0, 100), r.nextFloat(0, 100), r.nextFloat(0, 100));
    }
    public void createPolygon(vectorM v1, vectorM v2, vectorM v3, Boolean doInversion){
        Polygon[] newArr = Arrays.copyOf(allPolygons, allPolygons.length + 2);
        newArr[allPolygons.length] = new Polygon(v1, v2, v3, doInversion);
        allPolygons = newArr;
    } 
    private Polygon[] orderPolygons(Polygon[] polys){
        Polygon[] newPolys = Arrays.copyOf(polys, polys.length-1);

        int[] removeIndicies = new int[0];
        for(int i = 0; i < newPolys.length; i++){
            if(!camera.isWithinFrustum(newPolys[i].centerPos)) {
                int[] newIndicies = Arrays.copyOf(removeIndicies, removeIndicies.length + 1);
                newIndicies[removeIndicies.length] = i;
                removeIndicies = newIndicies;
            }
        }

        System.out.println(removeIndicies.length);

        newPolys = removeFromPolygonArray(newPolys, removeIndicies);

        int checks = 0;

        while(checks < 100){
            // itterate over all polys, if the distance to camera is smaller, swap the one in front of a given polygon
            int totalSwaps = 0;
            for(int i = 0; i < newPolys.length; i++){
                if(i + 1 < newPolys.length && polygonHandler.getDistToPos(newPolys[i+1], camera.position) < polygonHandler.getDistToPos(newPolys[i], camera.position)){
                    Polygon a = newPolys[i];
                    newPolys[i] = newPolys[i+1];
                    newPolys[i+1] = a;
                    totalSwaps ++;
                }
            }
            if(totalSwaps == 0) break; // exit sorting when there are no more issues
            checks ++;
        }
        System.out.println(newPolys.length);
        
        return newPolys;
    }
    public Polygon[] removeFromPolygonArray(Polygon[] array, int[] indicies){
        Polygon[] newArr = new Polygon[array.length - (indicies.length)];
        int off = 0;
        for(int i = 0; i < newArr.length; i++){
            if(!includes(indicies, i)) {
                newArr[i - off] = array[i];
            } else off ++;
        }
        return newArr;
    }
    public void addToPolygons(Polygon[] polys){
        for (Polygon poly : polys) {
            Polygon[] newArr = Arrays.copyOf(allPolygons, allPolygons.length + 1);
            newArr[allPolygons.length] = poly;
            allPolygons = newArr;
        }
    }
    public boolean includes(int[] array, int value){
        for(int i : array){
            if(i == value) return true;
        }
        return false;
    }
    public String arrayAsString(Polygon[] array){
        String finalString = "";
        for(Polygon poly : array){
            if(poly == null) finalString += "null_value\n";
            else finalString += "Polygon: (X: " + poly.centerPos.x + ", Y: " + poly.centerPos.y + ", Z: " + poly.centerPos.z + ")\n";
        }
        return finalString;
    }
}
