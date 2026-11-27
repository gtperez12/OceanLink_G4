package beans;

public class Paginacion {

    public static final int TAMANIO = 10;

    private int pagina;
    private int tamanio;
    private int totalRegistros;
    private String url;

    public Paginacion() {
        this.pagina = 1;
        this.tamanio = TAMANIO;
    }

    public Paginacion(String pagina) {
        this();
        try {
            this.pagina = Integer.parseInt(pagina.trim());
        } catch (NumberFormatException | NullPointerException e) {
            this.pagina = 1;
        }
        if (this.pagina < 1) {
            this.pagina = 1;
        }
    }

    public int getPagina() {
        return pagina;
    }

    public void setPagina(int pagina) {
        this.pagina = pagina;
    }

    public int getTamanio() {
        return tamanio;
    }

    public void setTamanio(int tamanio) {
        this.tamanio = tamanio;
    }

    public int getTotalRegistros() {
        return totalRegistros;
    }

    public void setTotalRegistros(int totalRegistros) {
        this.totalRegistros = totalRegistros;
        if (pagina > getTotalPaginas()) {
            pagina = getTotalPaginas();
        }
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getTotalPaginas() {
        if (totalRegistros <= 0) {
            return 1;
        }
        return (totalRegistros + tamanio - 1) / tamanio;
    }

    public int getInicio() {
        return (pagina - 1) * tamanio;
    }

    public int getFin() {
        return Math.min(getInicio() + tamanio, totalRegistros);
    }
}
