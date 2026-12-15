import org.esa.snap.core.dataop.resamp.Resampling;
import java.util.Locale;
public class Front extends GlacierProbe {
    double[][] grid=new double[N][N];
    @Override public boolean getSamples(int[] x,int[] y,double[][] s){
        for(int i=0;i<y.length;i++)for(int j=0;j<x.length;j++)s[i][j]=grid[y[i]][x[j]];
        return true;
    }
    void run(double low,double high,Resampling r)throws Exception{
        for(int i=0;i<N;i++)for(int j=0;j<N;j++){
            double sum=0;
            for(int u=-2;u<=2;u++)for(int v=-2;v<=2;v++)sum+=2*(j+u)+i+v<48?low:high;
            grid[i][j]=sum/25;
        }
        var idx=r.createIndex();
        double min=100,max=-100; int neg=0,out=0;
        for(int y=340;y<=980;y++)for(int x=340;x<=980;x++){
            r.computeCornerBasedIndex((x-20)/40.,(y-20)/40.,N,N,idx);
            double a=(float)r.resample(this,idx);
            if(!Double.isFinite(a))throw new ArithmeticException();
            min=Math.min(min,a); max=Math.max(max,a);
            if(a<0)neg++;
            if(a<low-1e-6||a>high+1e-6)out++;
        }
        System.out.printf(Locale.ROOT,"%.3f,%.3f,%s,410881,%.8f,%.8f,%d,%d%n",low,high,r.getName(),min,max,neg,out);
    }
    public static void main(String[] args)throws Exception{
        System.out.println("low,high,method,pixels,min_m_per_day,max_m_per_day,negative,outside_input_range");
        for(double[] pair:new double[][]{{0.01,4.99},{0.01,1},{0.2,1},{1,1}})
            for(var r:new Resampling[]{Resampling.BICUBIC_INTERPOLATION,Resampling.BILINEAR_INTERPOLATION})
                new Front().run(pair[0],pair[1],r);
    }
}
