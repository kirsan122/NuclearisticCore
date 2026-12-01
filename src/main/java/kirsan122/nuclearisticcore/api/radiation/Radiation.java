package kirsan122.nuclearisticcore.api.radiation;

public class Radiation implements IRadiation {
    private float radiation = 0;

    @Override
    public float getRadiation() { return this.radiation; }

    @Override
    public void setRadiation(float value) { this.radiation = Math.max(0, value); }

    @Override
    public void addRadiation(float value) { this.radiation = Math.max(0, this.radiation + value); }
}
