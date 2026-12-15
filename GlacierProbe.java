import org.esa.snap.core.dataop.resamp.Resampling;
import java.util.Locale;
public class GlacierProbe implements Resampling.Raster {
    static final int N=32;
    double[] v=new double[N];
    public int getWidth(){return N;}
    public int getHeight(){return N;}
    public boolean getSamples(int[] x,int[] y,double[][] s){
        for(int i=0;i<y.length;i++) for(int j=0;j<x.length;j++) s[i][j]=v[x[j]];
        return true;
    }
    void probe(String scenario,int half,Resampling r)throws Exception {
        // Positive, parallel displacements. A box average reduces to 1D for identical rows.
        for(int i=0;i<N;i++){
            double sum=0;
            for(int j=i-half;j<=i+half;j++) sum+=switch(scenario){
                case "step" -> j<16?0.01:4.99;
                case "ramp" -> 1+j/16.;
                default -> 2.0;
            };
            v[i]=sum/(2*half+1);
        }
        var idx=r.createIndex();
        double lo=100,hi=-100,err=0; int neg=0,over=0,minX=0,out=0;
        for(int x=340;x<=980;x++){
            double j=(x-20)/40.;
            r.computeCornerBasedIndex(j,12.25,N,N,idx);
            double a=(float)r.resample(this,idx);
            if(a<lo){lo=a;minX=x;}
            hi=Math.max(hi,a);
            if(a<0)neg++;
            if(a>5)over++;
            if(a<v[(int)j]-1e-6||a>v[(int)j+1]+1e-6)out++;
            if(j==(int)j)err=Math.max(err,Math.abs(a-v[(int)j]));
        }
        System.out.printf(Locale.ROOT,"%s,%d,%s,641,%.8f,%.8f,%d,%d,%d,%d,%.3g%n",scenario,2*half+1,r.getName(),lo,hi,minX,neg,over,out,err);
    }
    public static void main(String[] args)throws Exception{
        System.out.println("input,box,method,pixels,min_m_per_day,max_m_per_day,min_x,negative,above_5,outside_local_bounds,max_node_error");
        for(String s:new String[]{"step","flat","ramp"})for(int h:new int[]{2,0})
        for(var r:new Resampling[]{Resampling.BICUBIC_INTERPOLATION,Resampling.BILINEAR_INTERPOLATION,Resampling.CUBIC_CONVOLUTION,Resampling.BISINC_5_POINT_INTERPOLATION,Resampling.NEAREST_NEIGHBOUR})
            new GlacierProbe().probe(s,h,r);
    }
}
