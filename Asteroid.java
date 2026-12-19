public class Asteroid
{
    private String name;
    private double diameterMeters;
    private double velocityKmPerSec;
    private double missDistanceLunar;
    private boolean isHazardous;

    public Asteroid(String name, double diameterMeters, double velocityKmPerSec, double missDistanceLunar, boolean isHazardous)
    {
        this.name = name;
        this.diameterMeters = diameterMeters;
        this.velocityKmPerSec = velocityKmPerSec;
        this.missDistanceLunar = missDistanceLunar;
        this.isHazardous = isHazardous;
    }
    public String getName()
    {
        return name;
    }
    public double getDiameterMeters()
    {
        return diameterMeters;
    }
    public double getVelocityKmPerSec()
    {
        return velocityKmPerSec;
    }
    public double getMissDistanceLunar()
    {
        return missDistanceLunar;
    }
    public boolean isHazardous()
    {
        return isHazardous;
    }
    public double getDiameterFeet() {
        return diameterMeters * 3.28084;
    }

    public double getSpeedMph() {
        return velocityKmPerSec * 2236.94;
    }
    public double getMissDistanceKm() {
        return missDistanceLunar * 384400.0;
    }

    @Override
    public String toString() {
        String hazardLabel = isHazardous ? "HAZARDOUS" : "Safe";
        return String.format("%-14s | Diameter: %6.1f m | Speed: %6.2f km/s | Miss: %6.2f LD | %s",
                name, diameterMeters, velocityKmPerSec, missDistanceLunar, hazardLabel);
    }
}
