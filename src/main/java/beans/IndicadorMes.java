package beans;

public class IndicadorMes {

    private String mes;
    private double capacidadUtilizada;
    private double capacidadTotal;
    private int segmentosAlta;
    private int incidencias;
    private int mantenimientos;

    public IndicadorMes() {
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public double getCapacidadUtilizada() {
        return capacidadUtilizada;
    }

    public void setCapacidadUtilizada(double capacidadUtilizada) {
        this.capacidadUtilizada = capacidadUtilizada;
    }

    public double getCapacidadTotal() {
        return capacidadTotal;
    }

    public void setCapacidadTotal(double capacidadTotal) {
        this.capacidadTotal = capacidadTotal;
    }

    public int getSegmentosAlta() {
        return segmentosAlta;
    }

    public void setSegmentosAlta(int segmentosAlta) {
        this.segmentosAlta = segmentosAlta;
    }

    public int getIncidencias() {
        return incidencias;
    }

    public void setIncidencias(int incidencias) {
        this.incidencias = incidencias;
    }

    public int getMantenimientos() {
        return mantenimientos;
    }

    public void setMantenimientos(int mantenimientos) {
        this.mantenimientos = mantenimientos;
    }

    public double getPorcentajeUso() {
        if (capacidadTotal <= 0) {
            return 0;
        }
        return capacidadUtilizada * 100.0 / capacidadTotal;
    }
}
