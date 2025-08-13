public class Direction {
    float yRotation = 0;
    float zRotation = 0;

    public Direction(float yRotation, float zRotation){
        this.yRotation = yRotation;
        this.zRotation = zRotation;
    }
    public vectorM getVector(){
        return new vectorM((float) Math.cos(this.yRotation), (float) this.zRotation / Constants.PIover3, (float) Math.cos(this.yRotation + Constants.halfPI));
    }
    public void rotateBy(float y, float z){
        this.yRotation += y;
        this.zRotation += z;
    }
    public Direction copy(){
        return new Direction(this.yRotation, this.zRotation);
    }
}

