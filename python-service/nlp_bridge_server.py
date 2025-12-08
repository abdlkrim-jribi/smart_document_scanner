from flask import Flask, request, jsonify

app = Flask(__name__)

@app.route('/analyze', methods=['POST'])
def analyze():
    data = request.get_json()
    text = data.get('text', '')
    print(f"Python Logic Received: {text}")
    
    # Perform "Analysis" logic here
    analyzed_text = f"Python Analyzed: {text} [Length: {len(text)}]"
    
    return jsonify({'result': analyzed_text})

if __name__ == "__main__":
    print("Python Logic Server running on port 5000...")
    app.run(port=5000)
