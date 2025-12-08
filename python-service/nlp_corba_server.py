import sys
import os

# Note: In a real environment, you would run 'omniidl -bpython TextAnalysis.idl' to generate stubs
# Since we don't have omniidl installed in this environment, we will mock the behavior for the sake of the example
# or assume the user will run the IDL compiler.

# For this "add another language implementation" task, I will provide the code assuming stubs exists.
# START STUB MOCK
try:
    from omniORB import CORBA
    import CosNaming
    import NLP, NLP__POA
except ImportError:
    # This is expected if IDL compilation hasn't happened or omniORB is missing.
    print("WARNING: omniORB or stubs missing. Running in MOCK mode.")
    
    # Mock classes to allow syntax check
    class CORBA:
        ORB_ID = "omniORB4"
        class ORB_init:
            def __init__(self, args, id): pass
            def resolve_initial_references(self, name):
                if name == "RootPOA":
                    return NLP__POA()
                return None
            def object_to_string(self, obj):
                return "IOR:MOCK_IOR_STRING"
            def run(self):
                print("MOCK ORB: Running... (Press Ctrl+C to stop)")
                import time
                try:
                    while True: time.sleep(1)
                except KeyboardInterrupt:
                    print("MOCK ORB: Stopped.")

    class NLP__POA:
        def _get_the_POAManager(self):
            class Manager:
                def activate(self): pass
            return Manager()
        class TextAnalyzer:
            def _this(self): return self
    
    class CosNaming:
        class NamingContext: pass
        class NameComponent: 
            def __init__(self, id, kind): pass


class TextAnalyzer_i (NLP__POA.TextAnalyzer):
    def analyze(self, text):
        print(f"Received text for analysis: {text}")
        return f"Python CORBA Service analyzed: {text} (Length: {len(text)})"

def main():
    # Initialize the ORB
    orb = CORBA.ORB_init(sys.argv, CORBA.ORB_ID)

    # Obtain a reference to the root POA
    poa = orb.resolve_initial_references("RootPOA")

    # Create an instance of the TextAnalyzer
    service = TextAnalyzer_i()

    # Activate the object
    obj = service._this()

    # Obtain a reference to the Naming Service
    try:
        objRef = orb.resolve_initial_references("NameService")
        naming_context = objRef._narrow(CosNaming.NamingContext)
        
        # Bind the object context to the name
        name = [CosNaming.NameComponent("TextAnalyzer", "")]
        naming_context.rebind(name, obj)
        print("TextAnalyzer Server ready...")
    except Exception as e:
        print(f"Failed to bind to NameService: {e}")
        # Fallback: Print IOR so we can use it directly if NameService isn't running
        print(f"IOR: {orb.object_to_string(obj)}")

    # Activate the POA manager
    poa._get_the_POAManager().activate()

    # Block for requests
    orb.run()

if __name__ == "__main__":
    main()
