package NLP;

/**
 * Helper class for : TextAnalyzer
 * 
 * @author OpenORB Compiler
 */
public class TextAnalyzerHelper {
    /**
     * Insert TextAnalyzer into an any
     * 
     * @param a an any
     * @param t TextAnalyzer value
     */
    public static void insert(org.omg.CORBA.Any a, NLP.TextAnalyzer t) {
        a.insert_Object(t, type());
    }

    /**
     * Extract TextAnalyzer from an any
     * 
     * @param a an any
     * @return TextAnalyzer value
     */
    public static NLP.TextAnalyzer extract(org.omg.CORBA.Any a) {
        if (!a.type().equal(type()))
            throw new org.omg.CORBA.BAD_PARAM();
        return narrow(a.extract_Object());
    }

    //
    // Internal TypeCode value
    //
    private static org.omg.CORBA.TypeCode _tc = null;

    /**
     * Return the TextAnalyzer TypeCode
     * 
     * @return a TypeCode
     */
    public static org.omg.CORBA.TypeCode type() {
        if (_tc == null) {
            org.omg.CORBA.ORB orb = org.omg.CORBA.ORB.init();
            _tc = orb.create_interface_tc(id(), "TextAnalyzer");
        }
        return _tc;
    }

    /**
     * Return the TextAnalyzer IDL ID
     * 
     * @return an ID
     */
    public static String id() {
        return "IDL:NLP/TextAnalyzer:1.0";
    }

    /**
     * Read TextAnalyzer from a marshalled stream
     * 
     * @param istream the input stream
     * @return TextAnalyzer value
     */
    public static NLP.TextAnalyzer read(org.omg.CORBA.portable.InputStream istream) {
        return (NLP.TextAnalyzer) istream.read_Object(NLP.TextAnalyzer.class);
    }

    /**
     * Write TextAnalyzer into a marshalled stream
     * 
     * @param ostream the output stream
     * @param value   TextAnalyzer value
     */
    public static void write(org.omg.CORBA.portable.OutputStream ostream, NLP.TextAnalyzer value) {
        ostream.write_Object((org.omg.CORBA.Object) value);
    }

    /**
     * Narrow CORBA object
     * 
     * @param obj the CORBA object
     * @return TextAnalyzer value
     */
    public static NLP.TextAnalyzer narrow(org.omg.CORBA.Object obj) {
        if (obj == null)
            return null;
        if (obj instanceof NLP.TextAnalyzer)
            return (NLP.TextAnalyzer) obj;

        if (obj._is_a(id())) {
            _TextAnalyzerStub stub = new _TextAnalyzerStub();
            stub._set_delegate(((org.omg.CORBA.portable.ObjectImpl) obj)._get_delegate());
            return stub;
        }

        throw new org.omg.CORBA.BAD_PARAM();
    }

    /**
     * Unchecked Narrow CORBA object
     * 
     * @param obj the CORBA object
     * @return TextAnalyzer value
     */
    public static NLP.TextAnalyzer unchecked_narrow(org.omg.CORBA.Object obj) {
        if (obj == null)
            return null;
        if (obj instanceof NLP.TextAnalyzer)
            return (NLP.TextAnalyzer) obj;

        _TextAnalyzerStub stub = new _TextAnalyzerStub();
        stub._set_delegate(((org.omg.CORBA.portable.ObjectImpl) obj)._get_delegate());
        return stub;

    }

}
