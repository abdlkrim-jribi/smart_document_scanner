package NLP;

/**
 * Interface definition: TextAnalyzer.
 * 
 * @author OpenORB Compiler
 */
public interface TextAnalyzer extends TextAnalyzerOperations, org.omg.CORBA.Object, org.omg.CORBA.portable.IDLEntity {
    /**
     * Operation analyze
     */
    public String analyze(String text);

}
