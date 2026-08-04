
# ZincLang – A Dual‑Core Programming Ecosystem

**Version 1.6.1**  
*Codename: Kanao*

ZincLang is a modern, dual‑core programming ecosystem designed for both cross‑platform application development and high‑performance native scripting. It offers Python‑like readability with explicit typing, and seamlessly bridges the gap between the JVM and bare‑metal C++.

Instead of forcing one runtime for everything, ZincLang gives you a choice:

- **Grumpo (Java/JVM + OpenGL)**: Built for cross‑platform **Applications, UI, and Backends**. Runs on older systems and modern hardware alike, leveraging the vast Java ecosystem and OpenGL for graphical interfaces.
- **Kanao (C++ Native)**: Built for high‑performance **Game Engines, Real‑time Rendering, and Native Scripting**. Designed to talk directly to hardware, graphics APIs (Vulkan/DirectX), and physics engines.

Write your business logic once in Zinc scripts (`.zc`) and deploy it on the runtime that fits your performance needs.

---

## ✨ Features

- **Strong static typing** (`int`, `float`, `string`, `char`, `bool`, `void`, `null`, `star`)
- **Control flow**: `if`/`else`, `while`, `for`, `break`, `continue`, `return`
- **Functions** (`func` or explicit return types) and **Classes** (`class`, `extends`)
- **Dynamic module system** – import Zinc modules (`.zc`) or Java classes
- **Built‑in I/O**: `Print()` and `Input()`
- **Dual‑Core Architecture**: Choose the stable JVM (Grumpo) for UI/Backend or the native C++ engine (Kanao) for game development and rendering.
- **OpenGL UI Toolkit** (Grumpo): Build graphical user interfaces that run on older systems without requiring modern GPU features.
- **Standalone executable** (Windows) – package your JVM apps with no Java required.

---

## 🚀 Quick Start

### Prerequisites
- **Java JDK 17+** (for Grumpo / JVM runtime)
- **CMake & C++ Compiler** (for Kanao / Native engine – MSVC, GCC, or Clang)
- **Git** (optional)

### Build Grumpo (Java / JVM + OpenGL)

```bash
git clone https://github.com/yourusername/ZincLang.git
cd ZincLang
javac -d build/classes src/java/zinc/**/*.java
```

**Run the REPL:**
```bash
java -cp build/classes zinc.ZincLang
```

**Run a script:**
```bash
java -cp build/classes zinc.ZincLang examples/test.zc
```

### Build Kanao (C++ / Native Engine)

```bash
cd src/cpp
mkdir build && cd build
cmake .. 
make   # or nmake / msbuild on Windows
```

The native engine binary will be located in `src/cpp/build/`.

---

## 📦 Module System (Dynamic Import)

### Import a Zinc Module (Shared across both runtimes)
Place a `.zc` file – e.g., `math.zc` – in the same directory (or `lib/`, or a folder listed in `ZINC_PATH`).

**math.zc**
```c
export add;
func add(x, y) { return x + y; }
```

**main.zc**
```c
import math;
Print(math.add(3, 4));   // prints 7
```

### Import a Java Class (Grumpo only)

```c
import java.util.ArrayList;
var list = ArrayList();
list.add("Hello from Java");
Print(list.get(0));
```

---

## 📁 Project Structure

```
ZincLang/
├── src/
│   ├── java/                # Grumpo (JVM + OpenGL UI)
│   │   └── zinc/
│   │       ├── compiler/    # Lexer, Parser, AST
│   │       ├── runtime/     # Interpreter & VM
│   │       ├── stdlib/      # Built-in functions
│   │       └── graphics/    # OpenGL renderer for UI
│   └── cpp/                 # Kanao (Native Engine)
│       ├── engine/          # Core game loop & ECS
│       ├── renderer/        # Vulkan/OpenGL wrappers
│       ├── native_bridge/   # JNI or IPC communication layer
│       └── include/         # Public C++ headers
├── examples/                # .zc scripts for both runtimes
├── scripts/                 # Build automation (bat/sh)
├── build/                   # Compiled artifacts (.class, .exe, .dll, .so)
├── LICENSE
├── CONTRIBUTING.md
└── README.md
```

---

## 🧪 Building a Native Windows Executable (Grumpo only)

Package your JVM application into a standalone `.exe`:

```bash
zincextender.bat .\build\classes\zinc_beta ZincLang
```

The resulting executable will be located in `build\ZincLang\`.

---

## 🗺️ Roadmap

- **Grumpo 2.0**: Full OpenGL UI widget toolkit (buttons, text fields, canvas) for legacy and modern systems.
- **Kanao 1.0**: Entity‑Component‑System (ECS) for game development and high‑frequency trading backends.

---

## ⚖️ License

ZincLang is released under the **Business Source License 1.1**.  
See `LICENSE` for details. The code will become GPL‑licensed after the Change Date (2029-05-07).

---

## 🤝 Contributing

We welcome contributions under the **Contributor Promise**. Please read `CONTRIBUTING.md` before submitting pull requests.

---

## 📚 Documentation

Full documentation is available at [https://zinclang.github.io](https://zinclang.github.io) (coming soon).

---

## 🧠 Acknowledgements

Built with inspiration from *Crafting Interpreters*, the Java ecosystem, and the C++ game development community.

---

**Maintainer:** Alex XZ Dev
```
