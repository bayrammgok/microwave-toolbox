import eu.esa.sar.insar.gpf.OffsetTrackingOp;
import org.esa.snap.core.datamodel.*;
import org.esa.snap.engine_utilities.datamodel.*;
import org.esa.snap.engine_utilities.gpf.StackUtils;
import org.geotools.referencing.CRS;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
public class Real {
 static int n=1536;
 static String band(Product p,String in,String suffix)throws Exception{
  Band b=p.addBand("Intensity_VV_"+suffix,ProductData.TYPE_FLOAT32);
  float[] a=new float[n*n];ByteBuffer.wrap(Files.readAllBytes(Path.of(in+".bin"))).asFloatBuffer().get(a);
  for(float z:a)if(!Float.isFinite(z)||z<=0)throw new AssertionError("invalid RTC");
  b.setUnit(Unit.INTENSITY); b.setRasterData(ProductData.createInstance(a));return b.getName();
 }
 static void save(String file,float[] a)throws Exception{
  try(var out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(file)))){for(float x:a)out.writeFloat(x);}
 }
 public static void main(String[] args)throws Exception{
  for(int k=0;k<2;k++){
   Product p=new Product("S1_RTC","GRD",n,n);
   p.setSceneGeoCoding(new CrsGeoCoding(CRS.decode("EPSG:32628",true),n,n,421855,7125555,10,10));
   String[] dates={"04-AUG-2024 18:42:55.233821","16-AUG-2024 18:42:55.027839","28-AUG-2024 18:42:55.395596"};
   p.setStartTime(ProductData.UTC.parse(dates[k]));p.setEndTime(ProductData.UTC.parse(dates[k+1]));
   var m=AbstractMetadata.getAbstractedMetadata(p);
   AbstractMetadata.setAttribute(m,AbstractMetadata.coregistered_stack,1);
   AbstractMetadata.setAttribute(m,AbstractMetadata.range_spacing,10.);
   AbstractMetadata.setAttribute(m,AbstractMetadata.azimuth_spacing,10.);
   AbstractMetadata.setAttribute(m,AbstractMetadata.first_line_time,p.getStartTime());
   var sec=new MetadataElement("secondary");
   AbstractMetadata.getSecondaryMetadata(p.getMetadataRoot()).addElement(sec);
   sec.setAttributeUTC(AbstractMetadata.first_line_time,p.getEndTime());
   StackUtils.saveReferenceProductBandNames(p,new String[]{band(p,k==0?"8":"4","ref")});
   StackUtils.saveSecondaryProductBandNames(p,"secondary",new String[]{band(p,k==0?"4":"0","sec1")});
   var op=new OffsetTrackingOp();op.setSourceProduct(p);
   var target=op.getTargetProduct();
   var b=target.getBandAt(0);float[] a=b.readPixels(0,0,n,n,(float[])null);
   String prefix=args[0]+k;
   save(prefix+".bin",a);
   var f=OffsetTrackingOp.class.getDeclaredField("velocityData");f.setAccessible(true);
   var v=(OffsetTrackingOp.VelocityData)f.get(op);
   try(var out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(prefix+".grid")))){
    for(int i=0;i<38;i++)for(int j=0;j<38;j++){
     out.writeDouble(v.velocity[i][j]);out.writeDouble(v.secGCPx[i][j]);out.writeDouble(v.secGCPy[i][j]);
    }
   }
   System.out.println(prefix+" "+b.getName()+" "+a.length);
   op.dispose();p.dispose();
  }
  System.exit(0);
 }
}
