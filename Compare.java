import org.esa.snap.core.dataop.resamp.Resampling;
import java.util.*;
public class Compare extends Front {
    static volatile double sum;
    double value(String s,double x,double y){
        return switch(s){
            case "smooth" -> 2 + Math.sin(x*.31)*Math.cos(y*.23);
            case "ramp" -> 1+(x+y)/32;
            case "flat" -> 2;
            default -> {
                double v=0;
                for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)
                    v+=((x+j)*2+(s.equals("line")?16:y+i)<48?.01:4.99);
                yield v/25;
            }
        };
    }
    void init(String s){
        for(int y=0;y<N;y++)for(int x=0;x<N;x++)grid[y][x]=value(s,x,y);
    }
    double scan(String s,Resampling r,int limit,boolean stats)throws Exception{
        var idx=r.createIndex();
        double min=100,max=-100,err=0,total=0; int bad=0,neg=0,changed=0;
        for(int y=340;y<=980;y++)for(int x=340;x<=980;x++){
            double j=(x-20)/40., i=(y-20)/40.;
            r.computeCornerBasedIndex(j,i,N,N,idx);
            double a=limit==2&&!stats?0:r.resample(this,idx);
            double z=(float)(limit==2?OffsetTrackingOp.resampleSpeed(r,this,idx,5.0):limit==1?OffsetTrackingOp.boundSpeed(a,grid,j,i):a);
            total+=z;
            if(stats){
                if(!Double.isFinite(z))throw new ArithmeticException();
                if(z<0)neg++;
                if(z<0||z>5)bad++;
                min=Math.min(min,z);max=Math.max(max,z);
                if(z!=(float)a)changed++;
                if(!s.equals("line")&&!s.equals("front"))err+=Math.pow(z-value(s,j,i),2);
            }
        }
        if(stats)System.out.printf(Locale.ROOT,"%s,%s,%d,%.8f,%.8f,%d,%d,%d,%s%n",s,r.getName(),limit,min,max,neg,bad,changed,s.equals("line")||s.equals("front")?"":Math.sqrt(err/410881));
        return total;
    }
    public static void main(String[] args)throws Exception{
        Compare t=new Compare();
        if(args.length==0){
            System.out.println("field,kernel,limited,min,max,negative,out_of_range,changed,rmse");
            for(String s:new String[]{"front","line","smooth","ramp","flat"}){
                t.init(s);
                for(var r:new Resampling[]{Resampling.BICUBIC_INTERPOLATION,Resampling.CUBIC_CONVOLUTION,Resampling.BISINC_5_POINT_INTERPOLATION,Resampling.BILINEAR_INTERPOLATION}){
                    for(int mode=0;mode<3;mode++)t.scan(s,r,mode,true);
                    
                }
            }
            return;
        }
        System.out.println("field,rep,limited,ms,checksum");
        for(String s:new String[]{"front","smooth"}){
            t.init(s);
            for(int n=-12;n<30;n++)for(int k=0;k<3;k++){
                int lim=Math.floorMod(n+k,3);
                long start=System.nanoTime();
                sum=t.scan(s,Resampling.BICUBIC_INTERPOLATION,lim,false);
                double ms=(System.nanoTime()-start)/1e6;
                if(n>=0)System.out.println(s+","+n+","+lim+","+ms+","+sum);
            }
        }
    }
}
