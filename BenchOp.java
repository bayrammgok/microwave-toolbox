import org.esa.snap.core.dataop.resamp.Resampling;
class OffsetTrackingOp {
    static double boundSpeed(double speed, double[][] grid, double x, double y) {
        if (!Double.isFinite(speed)) {
            return speed;
        }
        final int lastY = grid.length - 1;
        final int lastX = grid[0].length - 1;
        final int x0 = Math.clamp((int) Math.floor(x), 0, lastX);
        final int x1 = Math.clamp((int) Math.ceil(x), 0, lastX);
        final int y0 = Math.clamp((int) Math.floor(y), 0, lastY);
        final int y1 = Math.clamp((int) Math.ceil(y), 0, lastY);
        final double a = grid[y0][x0];
        final double b = grid[y0][x1];
        final double c = grid[y1][x0];
        final double d = grid[y1][x1];
        final double low = Math.min(Math.min(a, b), Math.min(c, d));
        final double high = Math.max(Math.max(a, b), Math.max(c, d));
        return Math.max(low, Math.min(speed, high));
    }
    static double resampleSpeed(Resampling method, Resampling.Raster raster, Resampling.Index index,
                                double maxVelocity) throws Exception {
        final double speed = method.resample(raster, index);
        if (speed < 0.0 || speed > maxVelocity) {
            return Double.isFinite(speed) ? (speed < 0.0 ? 0.0 : maxVelocity) : speed;
        }
        return speed;
    }

 }
