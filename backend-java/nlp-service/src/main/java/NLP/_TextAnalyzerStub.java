package NLP;

/**
 * Stub for TextAnalyzer
 * 
 * @author OpenORB Compiler
 */
public class _TextAnalyzerStub extends org.omg.CORBA.portable.ObjectImpl implements NLP.TextAnalyzer {
    private static final String[] _ids_list = {
            "IDL:NLP/TextAnalyzer:1.0"
    };

    public String[] _ids() {
        return _ids_list;
    }

    public final static java.lang.Class _opsClass = NLP.TextAnalyzer.class;

    /**
     * Operation analyze
     */
    public String analyze(String text) {
        while (true) {
            if (!this._is_local()) {
                org.omg.CORBA.portable.InputStream _input = null;
                try {
                    org.omg.CORBA.portable.OutputStream _output = this._request("analyze", true);
                    _output.write_string(text);
                    _input = this._invoke(_output);
                    String _arg_ret = _input.read_string();
                    return _arg_ret;
                } catch (org.omg.CORBA.portable.RemarshalException _exception) {
                    continue;
                } catch (org.omg.CORBA.portable.ApplicationException _exception) {
                    String _exception_id = _exception.getId();
                    throw new org.omg.CORBA.UNKNOWN("Unexpected User Exception: " + _exception_id);
                } finally {
                    this._releaseReply(_input);
                }
            } else {
                // Local servant implementation not supported in this mock
                throw new org.omg.CORBA.NO_IMPLEMENT();
            }
        }
    }

}
