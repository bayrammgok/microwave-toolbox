import eu.esa.sar.insar.gpf.OffsetTrackingOp;
import org.esa.snap.core.datamodel.*;
import org.esa.snap.core.dataop.resamp.Resampling;
import org.esa.snap.core.gpf.internal.TileImpl;
import com.bc.ceres.core.ProgressMonitor;
import java.awt.*;
import java.awt.image.*;
import java.util.*;
public class BoundsCheck {
    static void set(OffsetTrackingOp op,String name,Object value)throws Exception {
        var field=OffsetTrackingOp.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(op,value);
    }
    static float[] render(OffsetTrackingOp op,Band b,int block)throws Exception{
        float[] data=new float[641*641];
        for(int y=340;y<=980;y+=block)for(int x=340;x<=980;x+=block){
            int w=Math.min(block,981-x),h=Math.min(block,981-y);
            var raster=Raster.createWritableRaster(new BandedSampleModel(DataBuffer.TYPE_FLOAT,w,h,1),new Point(x,y));
            var tile=new TileImpl(b,raster,new Rectangle(x,y,w,h));
            op.computeTileStack(Map.of(b,tile),tile.getRectangle(),ProgressMonitor.NULL);
            for(int j=0;j<h;j++)for(int i=0;i<w;i++)
                data[(y+j-340)*641+x+i-340]=tile.getSampleFloat(x+i,y+j);
        }
        return data;
    }
    public static void main(String[] args)throws Exception{
        var op=new OffsetTrackingOp();
        var product=new Product("probe","probe",1280,1280);
        Band b=product.addBand("Velocity",ProductData.TYPE_FLOAT32);
        var v=new OffsetTrackingOp.VelocityData(32,32);
        for(int i=0;i<32;i++)for(int j=0;j<32;j++)
            for(int u=-2;u<=2;u++)for(int w=-2;w<=2;w++)v.velocity[i][j]+=(2*(j+w)+i+u<48?.01:4.99)/25;
        set(op,"velocityAvailable",true);set(op,"velocityData",v);set(op,"targetProduct",product);
        for(String name:new String[]{"spacingX","spacingY"})set(op,name,40);
        for(String name:new String[]{"halfSpacingX","halfSpacingY"})set(op,name,20);
        for(String name:new String[]{"numGCPsPerAzLine","numGCPsPerRgLine"})set(op,name,32);
        for(var r:new Resampling[]{Resampling.BICUBIC_INTERPOLATION,Resampling.CUBIC_CONVOLUTION,
                Resampling.BISINC_5_POINT_INTERPOLATION,Resampling.BILINEAR_INTERPOLATION,Resampling.NEAREST_NEIGHBOUR}){
            set(op,"selectedResampling",r);
            float[] a=render(op,b,641);
            if(r==Resampling.BICUBIC_INTERPOLATION){
                try(var f=new java.io.PrintWriter(args.length==0?"raw2.csv":"limited2.csv")){
                    f.println("x,speed");
                    for(int x=340;x<=980;x++)f.println(x+","+a[320*641+x-340]);
                }
            }
            if(!Arrays.equals(a,render(op,b,113)))throw new AssertionError("Tile mismatch");
            int neg=0,out=0;float min=10,max=-10;
            for(float z:a){
                if(!Float.isFinite(z)) throw new AssertionError();
                if(z<0)neg++;
                if(z<0||z>5)out++;
                min=Math.min(min,z);max=Math.max(max,z);
            }
            System.out.println(r.getName()+","+min+","+max+","+neg+","+out+","+Arrays.hashCode(a));
            if(args.length>0 && out!=0)throw new AssertionError("Speed outside configured interval");
        }
    }
}
