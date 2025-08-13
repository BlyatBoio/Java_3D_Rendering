

public class vectorM {
    float x = 0;
    float y = 0;
    float z = 0;

    // possible constructors
    public vectorM(float x, float y){
        this.x = x;
        this.y = y;
    }
    
    public vectorM(int x, int y){
        this.x = x;
        this.y = y;
    }
    
    public vectorM(float x, float y, float z){
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    public vectorM(int x, int y, int z){
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public vectorM copy(){
        return new vectorM(this.x, this.y, this.z);
    }

    public vectorM add(vectorM vector){
        this.x += vector.x; 
        this.y += vector.y;
        this.z += vector.z;
        return this;
    }
    public vectorM sub(vectorM vector){
        this.x -= vector.x; 
        this.y -= vector.y;
        this.z -= vector.z;
        return this;
    }
    public vectorM mult(vectorM vector){
        this.x *= vector.x; 
        this.y *= vector.y;
        this.z *= vector.z;
        return this;
    }
    public vectorM mult(int value){
        this.x *= value; 
        this.y *= value;
        this.z *= value;
        return this;
    }
    public vectorM cross(vectorM vector){
        float value1 = (this.y * vector.z) - (this.z * vector.y);
        float value2 = (this.z * vector.x) - (this.x * vector.z);
        float value3 = (this.x * vector.y) - (this.y * vector.x);
        this.x = value1;
        this.y = value2;
        this.z = value3;
        return this;
    }
    public float dot(vectorM vector){
        float value1 = this.x * vector.x; 
        float value2 = this.y * vector.y;
        float value3 = this.z * vector.z;
        
        return value1 + value2 + value3;
    }
}
