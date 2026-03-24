import tkinter as tk
import random
import sys
import os
import time

class SnakeGame(tk.Tk):
    def __init__(self):
        super().__init__()
        
        self.title("Snake Game Final")
        self.geometry("800x800")
        self.resizable(False, False)

        self.width, self.height = 800, 800
        self.cell = 20 

        self.base_speed = 150
        self.speed = self.base_speed

        # 初始化蛇、方向、开始时间、障碍物、食物类型等
        self.snake = [(100, 100), (80, 100), (60, 100)]
        self.snake_dir = 'Right'
        self.start_time = None
        self.walls = []
        self.food_type = 1
        self.food = None
        self.game_over_flag = False

        # 创建主菜单界面
        self.menu = tk.Frame(self)
        self.menu.pack(fill="both", expand=True)
        tk.Label(self.menu, text='Snake Menu', font=('Arial', 22, 'bold')).pack(pady=20)
        tk.Button(self.menu, text='Start Game', height=2, width=15, command=self.launch_game).pack(pady=10)
        tk.Button(self.menu, text='Exit', height=2, width=15, command=self.quit).pack()

        self.main_frame = tk.Frame(self)
        self.board = tk.Canvas(self.main_frame, bg='black', width=self.width, height=self.height)

    def launch_game(self):
        self.menu.pack_forget()
        self.main_frame.pack(fill="both", expand=True)
        self.board.pack()

        self.snake = [(100, 100), (80, 100), (60, 100)]
        self.snake_dir = 'Right'
        self.game_over_flag = False
        self.start_time = time.time()
        self.speed = self.base_speed
        self.walls = self.create_walls(5)
        self.food = self.generate_food()
        self.bind("<KeyPress>", self.change_direction)
        self.update_board()
        self.run_loop()

    def run_loop(self):
        if not self.game_over_flag:
            self.advance_snake()     # 移动蛇
            self.consume_food()      # 吃食物判断
            self.detect_crash()      # 撞墙/撞自己/撞障碍判断
            self.adjust_speed()      # 动态加速逻辑
            self.after(self.speed, self.run_loop)  # 下一帧调用

    # 移动蛇
    def advance_snake(self):
        x, y = self.snake[0]
        if self.snake_dir == 'Left':
            x -= self.cell
        elif self.snake_dir == 'Right':
            x += self.cell
        elif self.snake_dir == 'Up':
            y -= self.cell
        elif self.snake_dir == 'Down':
            y += self.cell
        self.snake = [(x, y)] + self.snake[:-1]
        self.update_board()

    # 吃食物
    def consume_food(self):
        if self.snake[0] == self.food:
            for _ in range(self.food_type):
                self.snake.append(self.snake[-1])
            self.food = self.generate_food()
            self.update_board()

    # 判断游戏失败的情况
    def detect_crash(self):
        head = self.snake[0]
        if (
            head in self.snake[1:] or           # 撞自己
            head in self.walls or               # 撞障碍
            not (0 <= head[0] < self.width and 0 <= head[1] < self.height) or  # 撞边界
            len(self.snake) >= 8                # 达到最大长度
        ):
            self.show_gameover()

    def show_gameover(self):
        self.game_over_flag = True
        duration = int(time.time() - self.start_time)
        length = len(self.snake)
        self.board.create_text(self.width//2, self.height//2 - 30, text='Game Over', fill='white', font=('Arial', 24))
        self.board.create_text(self.width//2, self.height//2 + 10, text=f'Final Length: {length}', fill='white', font=('Arial', 18))
        self.board.create_text(self.width//2, self.height//2 + 40, text=f'Time: {duration} s', fill='white', font=('Arial', 18))
        self.board.create_text(self.width//2, self.height//2 + 80, text='Click to return', fill='white', font=('Arial', 16))
        self.unbind("<KeyPress>")
        self.board.bind("<Button-1>", lambda e: self.restart_game())

    # 重启游戏
    def restart_game(self):
        python = sys.executable
        os.execl(python, python, *sys.argv)

    def update_board(self):
        self.board.delete("all")
        for x, y in self.snake:
            self.board.create_rectangle(x, y, x + self.cell, y + self.cell, fill='green')

        food_color = 'yellow' if self.food_type == 1 else 'red'
        self.board.create_rectangle(self.food[0], self.food[1], self.food[0] + self.cell, self.food[1] + self.cell, fill=food_color)

        for wx, wy in self.walls:
            self.board.create_rectangle(wx, wy, wx + self.cell, wy + self.cell, fill='gray')

    # 动态速度调整逻辑：每5秒减少10ms，最低30ms
    def adjust_speed(self):
        elapsed = int(time.time() - self.start_time)
        self.speed = max(30, self.base_speed - (elapsed // 5) * 10)

    def change_direction(self, event):
        opposite = {'Left': 'Right', 'Right': 'Left', 'Up': 'Down', 'Down': 'Up'}
        if event.keysym in ['Left', 'Right', 'Up', 'Down'] and event.keysym != opposite[self.snake_dir]:
            self.snake_dir = event.keysym

    def generate_food(self):
        while True:
            x = random.randint(0, self.width // self.cell - 1) * self.cell
            y = random.randint(0, self.height // self.cell - 1) * self.cell
            pos = (x, y)
            if pos not in self.snake and pos not in self.walls:
                self.food_type = random.choice([1, 2])
                return pos

    # 随机生成障碍物
    def create_walls(self, count):
        wall_list = []
        while len(wall_list) < count:
            x = random.randint(0, self.width // self.cell - 1) * self.cell
            y = random.randint(0, self.height // self.cell - 1) * self.cell
            block = (x, y)
            if block not in self.snake and block != self.food and block not in wall_list:
                wall_list.append(block)
        return wall_list

# 程序入口
if __name__ == '__main__':
    SnakeGame().mainloop()
