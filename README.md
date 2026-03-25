# Java Computer Graphics & Image Processing Editor

This project is a comprehensive Computer Graphics and Image Processing desktop application built from scratch using Java (Swing/AWT). It features a wide array of algorithms, ranging from basic primitive drawing to complex pixel manipulations, spatial filtering, and image segmentation.

It was developed as the final project for the "Computer Graphics" course during my Erasmus exchange program.

## 🚀 Features (Implemented Tasks)

* **Task 1: Primitives:** Parametric drawing of Lines, Rectangles, and Ellipses.
* **Task 2: File I/O & Custom PPM Reader:** Capable of reading standard JPEG/PNG formats, as well as parsing `P3` (Text) and `P6` (Binary) `.ppm` images via a custom-built parser. Supports exporting to JPEG.
* **Task 3: Color Models:** Live RGB to CMYK color conversion calculator and visual rendering of the RGB Cube and HSV Cone on the canvas.
* **Task 4: Point Processing:** Negative image, Grayscale conversion, and Brightness adjustment.
* **Task 5: Histogram Operations:** Live histogram rendering, Histogram Stretching, and Histogram Equalization.
* **Task 7: Binarization:** Manual thresholding and automatic **Otsu's Thresholding** algorithm.
* **Task 8: Bezier Curves:** Interactive Bezier Curve drawing tool using mouse clicks to define control points.
* **Task 9: Geometric Transformations:** Translation, Rotation, and Scaling for drawn vectors and Bezier curves.
* **Task 11: Spatial Filters (Convolution):** Implementation of Mean Blur, Gaussian Blur, Median Filter, Sharpening, and Sobel Edge Detection via custom convolution kernels.
* **Task 12: Mathematical Morphology:** Erosion, Dilation, Opening, and Closing algorithms.
* **Task 13: Image Segmentation:** Interactive Region Growing algorithm based on mouse-click seed points.
![alt text](<Ekran görüntüsü 2026-03-25 165740.png>)

## 🛠️ Technologies Used

* **Language:** Java (JDK 8 or higher)
* **GUI & Graphics:** Java Swing, Java AWT, Java2D
* **Custom Parsers:** Original `PPMReader.java` implementation

## 💻 Installation and Setup

To compile and run the project locally, execute the following commands in your terminal:

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/erenunalsan/java-graphics-editor.git](https://github.com/erenunalsan/java-graphics-editor.git)
   cd java-graphics-editor