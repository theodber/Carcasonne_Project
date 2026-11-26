import asyncio
import websockets 
from aioconsole import ainput

async def reading(ws):
    try :
        async for message in ws:
            print(f">{message}")
    except websockets.ConnectionClosed:
        print("Connection closed")

async def writing(ws):
    while True:
        strInput = await ainput()
        if strInput == "quit":
            await ws.close()
            break
        else :
            await ws.send(strInput)


async def main():
    async with websockets.connect("ws://localhost:3000") as ws:
        await asyncio.gather(reading(ws),writing(ws))

if __name__ == "__main__":
    asyncio.run(main())



