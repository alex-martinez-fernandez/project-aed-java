package FileManager;

public class OutputFile {

    /** Character that separates the fields. InputFile uses the same one. */
    public static final char DELIMITER = ';';
    /** Number of columns of every row. */
    static final int NUM_COLUMNS = 13;
    /** First line of every file: the names of the 13 columns. */
    public static final String HEADER = "tipo;nombrePoblacion;responsable;dias;codigo;fechaNacimiento;"
            + "peso;sexo;temperatura;observaciones;mutacionX1;mutacionX2;mutacionY";
    /** The same delimiter as a String, to join texts with + */
    // we have ultiple options : Github comment to explain our decision
    static final String SEP = String.valueOf(DELIMITER);

}
