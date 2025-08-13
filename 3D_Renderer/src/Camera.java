public class Camera {
    vectorM position = new vectorM(0, 0, 0);

    float FOV = 0.4f;
    int screenResolution = 5;

    Direction forward = new Direction(0, 0);

    Raycast[] rays = new Raycast[0];
    int[] xs = new int[0];
    int[] ys = new int[0];

    //int[] defaultFill = new int[3];
    //int[] lastFill = new int[] {0, 0, 0};

    newKeylistener k;
    
    public Camera(newKeylistener keyListener, int screenWidth, int screenHeight){
        k = keyListener;

        xs = new int[(screenWidth/screenResolution) * (screenHeight/screenResolution)];
        ys = new int[(screenWidth/screenResolution) * (screenHeight/screenResolution)];
        rays = new Raycast[(screenWidth/screenResolution) * (screenHeight/screenResolution)];

        for(int x = 0; x < screenWidth / this.screenResolution; x++){
            for(int y = 0; y < screenHeight / this.screenResolution; y++){
                float xRot = map(x, 0, screenWidth / this.screenResolution, -FOV, FOV) * ((float) screenWidth / (float) screenHeight);
                float yRot = map(y, 0, screenHeight / this.screenResolution, -FOV, FOV);
                Direction newDirection = this.forward.copy();
                newDirection.rotateBy(xRot, yRot);
                xs[y+x*(screenHeight / this.screenResolution)] = x * this.screenResolution;
                ys[y+x*(screenHeight / this.screenResolution)] = y * this.screenResolution;
                rays[y+x*(screenHeight / this.screenResolution)] = new Raycast(this.position.copy(), newDirection.copy());
            }
        }
    }
    public void updateScreen(pixelPainter painter, Polygon[] polys){
        for (int i = 0; i < this.rays.length; i++) {
            painter.setPixelGroup(this.xs[i], this.ys[i], this.screenResolution, this.screenResolution, raycastHandler.cast(this.rays[i], polys));  
        }
    }
    public boolean control(float movedX, float movedY){
        float speed = 0.2f;
        boolean hasChanged = false;
        //if(k.keyIsDown(68)) {this.moveLocal(-speed, 0, 0); hasChanged = true;}
        if(k.keyIsDown(68)) {this.moveLocal(0, 0, speed); hasChanged = true;}
        //if(k.keyIsDown(65)) {this.moveLocal(speed, 0, 0); hasChanged = true;}
        if(k.keyIsDown(65)) {this.moveLocal(0, 0, -speed); hasChanged = true;}
        //if(k.keyIsDown(83)) {this.moveLocal(0, 0, -speed); hasChanged = true;}
        if(k.keyIsDown(83)) {this.moveLocal(speed, 0, 0); hasChanged = true;}
        //if(k.keyIsDown(87)) {this.moveLocal(0, 0, speed); hasChanged = true;}
        if(k.keyIsDown(87)) {this.moveLocal(-speed, 0, 0); hasChanged = true;}

        if(k.keyIsDown(32)) {this.move(0, speed, 0); hasChanged = true;}
        if(k.keyIsDown(16)) {this.move(0, -speed, 0); hasChanged = true;}

        float mouseDampening = 30f;
        this.rotateBy(-movedX / mouseDampening, -movedY / mouseDampening);
        if(Math.abs(movedX) + Math.abs(movedY) > 0)  hasChanged = true;
        return  hasChanged;
    }
    public void rotateBy(float y, float z){
        if (this.forward.zRotation + z > Constants.threeHalfPI || this.forward.zRotation + z < -Constants.threeHalfPI) z = 0;
        this.forward.rotateBy(y, z);
        for (Raycast ray : rays) {
            ray.direction.rotateBy(y, z);
        }
    }
    public void moveLocal(float x, float y, float z){
        //x = horizontal, z = directly in front of, y = up/down

        // the global variables that are applied directly to the x/y/z
        float xMove = 0;
        //float yMove = 0;
        float zMove = 0;

        // apply forward/back movement
        Direction newDir = this.forward.copy();

        newDir.rotateBy(Constants.threeFourthPI, 0);
        
        vectorM v = newDir.getVector();


        xMove += x * v.x;
        //yMove += x * v.y;
        zMove += x * v.z;

        // rotate forward to be right so positive = right, -= left
        newDir.rotateBy(Constants.halfPI, 0);

        v = newDir.getVector();
        // apply the local left movement
        xMove += z * v.x;
        //yMove += z * v.y;
        zMove += z * v.z;

        // rotate forward to be down so down = up, -= up
        newDir.rotateBy(-Constants.halfPI, Constants.halfPI);

        v = newDir.getVector();
        // apply the local left movement
        xMove += y * v.x;
        //yMove += y * v.y;
        zMove += y * v.z;

        // apply local movement
        this.move(xMove, 0, zMove);
    }
    public void move(float x, float y, float z){
        vectorM v = new vectorM(x, y, z);
        this.position.add(v);
        for (Raycast ray : this.rays) {
            raycastHandler.setPosition(ray, this.position);
        }
    }
    private float map(float value, float min1, float max1, float min2, float max2){
        return ((min1 - value) / (min1 - max1)) * (min2 - max2);
    }
    public float getMinViewAngle(){
        return this.forward.yRotation - FOV;
    }
    public float getMaxViewAngle(){
        return this.forward.yRotation + FOV;
    }
    public boolean isWithinFrustum(vectorM point){
        //System.out.println("Is In Frustum Called");
        int distToCam = (int) Math.sqrt(Math.pow(point.x - position.x, 2) + Math.pow(point.y - position.y, 2) + Math.pow(point.z - position.z, 2));
        vectorM minPos = this.position.copy().add(this.rays[0].direction.getVector().mult(distToCam));
        vectorM maxPos = this.position.copy().add(this.rays[this.rays.length-1].direction.getVector().mult(distToCam));
        if(minPos.x > maxPos.x){
            float a = minPos.x;
            minPos.x = maxPos.x;
            maxPos.x = a; 
        }
        if(minPos.y > maxPos.y){
            float a = minPos.y;
            minPos.y = maxPos.y;
            maxPos.y = a; 
        }
        if(minPos.z > maxPos.z){
            float a = minPos.z;
            minPos.z = maxPos.z;
            maxPos.z = a; 
        }
        //System.out.println("Min: " + minPos.x + ", " + minPos.y + ", " + minPos.z);
        //System.out.println("Max: " + maxPos.x + ", " + maxPos.y + ", " + maxPos.z);
        //System.out.println("Point: " + point.x + ", " + point.y + ", " + point.z);
        //System.out.println("\n");
        return (point.x > minPos.x && point.x < maxPos.x && point.y > minPos.y && point.y < maxPos.y && point.z > minPos.z && point.z < maxPos.z);
    }
}
