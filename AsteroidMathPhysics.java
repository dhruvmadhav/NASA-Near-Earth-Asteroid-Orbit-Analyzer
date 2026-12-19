

public class AsteroidMathPhysics
{

    private static final double ROCK_DENSITY_KG_M3 = 3000.0;
    // 1 Megaton of TNT in Joules
    private static final double JOULES_PER_MEGATON = 4.184e15;

    public static double calculateMassKg(Asteroid a) {
        double radiusMeters = a.getDiameterMeters() / 2.0;
        double volume = (4.0 / 3.0) * Math.PI * Math.pow(radiusMeters, 3);
        return volume * ROCK_DENSITY_KG_M3;
    }

    public static double calculateKineticEnergyJoules(Asteroid a) {
        double massKg = calculateMassKg(a);
        double velocityMs = a.getVelocityKmPerSec() * 1000.0;
        return 0.5 * massKg * Math.pow(velocityMs, 2);
    }

    public static double calculateMegatonsTNT(Asteroid a) {
        // TODO: Divide calculateKineticEnergyJoules(a) by JOULES_PER_MEGATON
        return calculateKineticEnergyJoules(a) / JOULES_PER_MEGATON;
    }

    public static double calculateGravitationalForce(Asteroid a)
    {
        double GravConstant = 6.67e-11;
        double earthMassKg = 5.9722e24;
        double massKg = calculateMassKg(a);
        double distanceMeters = a.getMissDistanceKm() * 1000.0;
        return (((GravConstant * earthMassKg)*(massKg))/Math.pow(distanceMeters, 2));

    }
}
