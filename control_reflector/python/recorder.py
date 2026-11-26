import websocket

def main() :
    ws = websocket.WebSocket()
    ws.connect("ws://localhost:3000")
    file = open("recorde.txt", "w")
    while True:
        strWrite = f"{ws.recv()} \n"
        file.write(strWrite)

if __name__ == "__main__":
    main()