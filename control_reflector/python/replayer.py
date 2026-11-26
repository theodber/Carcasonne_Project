import websocket

def main():
    file = open("recorde.txt", "rt")
    ws = websocket.WebSocket()
    ws.connect("ws://localhost:3000")
    lines = file.readlines()
    for line in lines:
        stripLine = line.strip()
        if (stripLine != "" and stripLine[0] != '#'):
            ws.send(stripLine)

if __name__ == "__main__":
    main()