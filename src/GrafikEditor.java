import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.Stack;


public class GrafikEditor extends JFrame {
    private MyCanvas canvas;
    
    // UI Bileşenleri
    private JComboBox<String> shapeTypeBox;
    private JTextField xField, yField, wField, hField;
    private JTextField rField, gField, bField;
    private JLabel cLabel, mLabel, yLabel, kLabel;
    private JTextField txField, tyField, rotField, scaleField;

    public GrafikEditor() {
        setTitle("Erasmus Computer Graphics - Final Project");
        setSize(1600, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        canvas = new MyCanvas(); // Canvas önce oluşturulmalı
        setupMenu(); // Menü sonra kurulmalı (canvas referansı için)

        add(new JScrollPane(canvas), BorderLayout.CENTER);

        // Üst Kontrol Panelleri
        JPanel topContainer = new JPanel(new GridLayout(3, 1));
        topContainer.add(createPrimitivePanel());
        topContainer.add(createColorPanel());
        topContainer.add(createTransformPanel());
        add(topContainer, BorderLayout.NORTH);

        setVisible(true);
    }

    private void setupMenu() {
        JMenuBar menuBar = new JMenuBar();
        
        // --- Task 2: File Menu (Reset Eklendi) ---
        JMenu fileMenu = new JMenu("File");
        
        JMenuItem openFileItem = new JMenuItem("Open (PPM/JPEG)");
        openFileItem.addActionListener(e -> openFile());
        
        JMenuItem saveItem = new JMenuItem("Save as JPEG");
        saveItem.addActionListener(e -> saveFile());
        
        // YENİ: Ekran Sıfırlama Butonu
        JMenuItem resetItem = new JMenuItem("Clear Canvas / Reset");
        resetItem.addActionListener(e -> {
            canvas.clearCanvas();
            JOptionPane.showMessageDialog(this, "Canvas Reset Successful!");
        });
        
        fileMenu.add(openFileItem); 
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(resetItem); // Menüye eklendi
        
        // --- Task 3: Color Models ---
        JMenu colorMenu = new JMenu("Task 3: Models");
        JCheckBoxMenuItem showModelsItem = new JCheckBoxMenuItem("Show RGB Cube & HSV Cone");
        showModelsItem.addActionListener(e -> canvas.setShowColorModels(showModelsItem.isSelected()));
        colorMenu.add(showModelsItem);

        // --- Task 4: Effects ---
        JMenu processMenu = new JMenu("Task 4: Effects");
        JMenuItem negItem = new JMenuItem("Negative");
        negItem.addActionListener(e -> canvas.applyNegative());
        JMenuItem grayItem = new JMenuItem("Grayscale");
        grayItem.addActionListener(e -> canvas.applyGrayscale());
        JMenuItem brightItem = new JMenuItem("Brightness (+20)");
        brightItem.addActionListener(e -> canvas.changeBrightness(20));
        processMenu.add(negItem); processMenu.add(grayItem); processMenu.add(brightItem);

        // --- Task 5: Histogram ---
        JMenu histMenu = new JMenu("Task 5: Histogram");
        JMenuItem stretchItem = new JMenuItem("Stretching");
        stretchItem.addActionListener(e -> canvas.applyHistogramStretching());
        JMenuItem equalItem = new JMenuItem("Equalization");
        equalItem.addActionListener(e -> canvas.applyHistogramEqualization());
        histMenu.add(stretchItem); histMenu.add(equalItem);

        // --- Task 7: Binarization ---
        JMenu binMenu = new JMenu("Task 7: Binarization");
        JMenuItem manualBin = new JMenuItem("Manual Threshold");
        manualBin.addActionListener(e -> {
            String val = JOptionPane.showInputDialog(this, "Threshold (0-255):", "128");
            if (val != null) try { canvas.applyBinarization(Integer.parseInt(val)); } catch(Exception ex){}
        });
        JMenuItem otsuBin = new JMenuItem("Auto Threshold (Otsu)");
        otsuBin.addActionListener(e -> canvas.applyOtsuBinarization());
        binMenu.add(manualBin); binMenu.add(otsuBin);

        // --- Task 8: Bezier ---
        JMenu bezierMenu = new JMenu("Task 8: Bezier");
        JCheckBoxMenuItem bezierMode = new JCheckBoxMenuItem("Enable Bezier Mode");
        bezierMode.addActionListener(e -> canvas.setMode(bezierMode.isSelected() ? MyCanvas.Mode.BEZIER : MyCanvas.Mode.NONE));
        JMenuItem clearBezier = new JMenuItem("Clear Bezier Only");
        clearBezier.addActionListener(e -> canvas.clearBezier());
        bezierMenu.add(bezierMode); bezierMenu.add(clearBezier);

        // --- Task 11: Filters ---
        JMenu filterMenu = new JMenu("Task 11: Filters");
        JMenuItem meanItem = new JMenuItem("Mean Filter (Blur)");
        meanItem.addActionListener(e -> { float v = 1f/9f; canvas.applyConvolution(new float[]{v,v,v, v,v,v, v,v,v}); });
        JMenuItem gaussItem = new JMenuItem("Gaussian Blur");
        gaussItem.addActionListener(e -> { canvas.applyConvolution(new float[]{1/16f, 2/16f, 1/16f, 2/16f, 4/16f, 2/16f, 1/16f, 2/16f, 1/16f}); });
        JMenuItem medianItem = new JMenuItem("Median Filter");
        medianItem.addActionListener(e -> canvas.applyMedianFilter());
        JMenuItem sharpItem = new JMenuItem("Sharpening");
        sharpItem.addActionListener(e -> { canvas.applyConvolution(new float[]{0, -1, 0, -1, 5, -1, 0, -1, 0}); });
        JMenuItem edgeItem = new JMenuItem("Edge Detection (Sobel)");
        edgeItem.addActionListener(e -> { canvas.applyConvolution(new float[]{-1, -1, -1, -1, 8, -1, -1, -1, -1}); });
        filterMenu.add(meanItem); filterMenu.add(gaussItem); filterMenu.add(medianItem); filterMenu.add(sharpItem); filterMenu.add(edgeItem);
        
        // --- Task 12: Morphology ---
        JMenu morphMenu = new JMenu("Task 12: Morphology");
        JMenuItem dilateItem = new JMenuItem("Dilation");
        dilateItem.addActionListener(e -> canvas.applyDilation());
        JMenuItem erodeItem = new JMenuItem("Erosion");
        erodeItem.addActionListener(e -> canvas.applyErosion());
        JMenuItem morphOpenItem = new JMenuItem("Opening");
        morphOpenItem.addActionListener(e -> { canvas.applyErosion(); canvas.applyDilation(); });
        JMenuItem closeItem = new JMenuItem("Closing");
        closeItem.addActionListener(e -> { canvas.applyDilation(); canvas.applyErosion(); });
        morphMenu.add(dilateItem); morphMenu.add(erodeItem); morphMenu.addSeparator(); morphMenu.add(morphOpenItem); morphMenu.add(closeItem);

        // --- Task 13: Segmentation ---
        JMenu segMenu = new JMenu("Task 13: Segmentation");
        JCheckBoxMenuItem regionMode = new JCheckBoxMenuItem("Region Growing Mode (Click Image)");
        regionMode.addActionListener(e -> {
            canvas.setMode(regionMode.isSelected() ? MyCanvas.Mode.REGION_GROWING : MyCanvas.Mode.NONE);
            if(regionMode.isSelected()) JOptionPane.showMessageDialog(this, "Click on the image to start Region Growing.");
        });
        segMenu.add(regionMode);

        menuBar.add(fileMenu);
        menuBar.add(colorMenu);
        menuBar.add(processMenu);
        menuBar.add(histMenu);
        menuBar.add(binMenu);
        menuBar.add(bezierMenu);
        menuBar.add(filterMenu);
        menuBar.add(morphMenu);
        menuBar.add(segMenu);

        setJMenuBar(menuBar);
    }

    // --- PANELS ---
    private JPanel createPrimitivePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Task 1: Primitives"));
        shapeTypeBox = new JComboBox<>(new String[]{"Line", "Rectangle", "Circle"});
        xField = new JTextField("50", 3); yField = new JTextField("50", 3);
        wField = new JTextField("100", 3); hField = new JTextField("100", 3);
        panel.add(new JLabel("Type:")); panel.add(shapeTypeBox);
        panel.add(new JLabel("X:")); panel.add(xField); panel.add(new JLabel("Y:")); panel.add(yField);
        panel.add(new JLabel("W:")); panel.add(wField); panel.add(new JLabel("H:")); panel.add(hField);
        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> {
            try {
                int x=Integer.parseInt(xField.getText()), y=Integer.parseInt(yField.getText());
                int w=Integer.parseInt(wField.getText()), h=Integer.parseInt(hField.getText());
                String t=(String)shapeTypeBox.getSelectedItem();
                Shape s=t.equals("Line")?new Line2D.Float(x,y,w,h):t.equals("Rectangle")?new Rectangle2D.Float(x,y,w,h):new Ellipse2D.Float(x,y,w,w);
                canvas.addShape(s);
            } catch (Exception ex) {}
        });
        panel.add(addBtn); return panel;
    }

    private JPanel createColorPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Task 3: Color Calculator"));
        rField = new JTextField("255", 3); gField = new JTextField("0", 3); bField = new JTextField("0", 3);
        cLabel = new JLabel("C:0.00"); mLabel = new JLabel("M:0.00"); yLabel = new JLabel("Y:0.00"); kLabel = new JLabel("K:0.00");
        panel.add(new JLabel("R:")); panel.add(rField); panel.add(new JLabel("G:")); panel.add(gField); panel.add(new JLabel("B:")); panel.add(bField);
        JButton convBtn = new JButton("Set & Calc");
        convBtn.addActionListener(e -> {
            try {
                double r=Integer.parseInt(rField.getText())/255.0, g=Integer.parseInt(gField.getText())/255.0, b=Integer.parseInt(bField.getText())/255.0;
                double k=1.0-Math.max(r,Math.max(g,b)), c=(k==1)?0:(1-r-k)/(1-k), m=(k==1)?0:(1-g-k)/(1-k), y=(k==1)?0:(1-b-k)/(1-k);
                cLabel.setText(String.format("C:%.2f",c)); mLabel.setText(String.format("M:%.2f",m)); yLabel.setText(String.format("Y:%.2f",y)); kLabel.setText(String.format("K:%.2f",k));
                canvas.setCurrentColor(new Color((int)(r*255),(int)(g*255),(int)(b*255)));
            } catch (Exception ex) {}
        });
        panel.add(convBtn); panel.add(cLabel); panel.add(mLabel); panel.add(yLabel); panel.add(kLabel); return panel;
    }

    private JPanel createTransformPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Task 9: Transform"));
        txField = new JTextField("0", 3); tyField = new JTextField("0", 3);
        panel.add(new JLabel("Tx:")); panel.add(txField); panel.add(new JLabel("Ty:")); panel.add(tyField);
        JButton transBtn = new JButton("Translate"); transBtn.addActionListener(e -> canvas.applyTranslation(d(txField), d(tyField)));
        panel.add(transBtn);
        rotField = new JTextField("45", 3); panel.add(new JLabel("Deg:")); panel.add(rotField);
        JButton rotBtn = new JButton("Rotate"); rotBtn.addActionListener(e -> canvas.applyRotation(d(rotField)));
        panel.add(rotBtn);
        scaleField = new JTextField("1.5", 3); panel.add(new JLabel("Scl:")); panel.add(scaleField);
        JButton scaleBtn = new JButton("Scale"); scaleBtn.addActionListener(e -> canvas.applyScaling(d(scaleField)));
        panel.add(scaleBtn); return panel;
    }
    private double d(JTextField f) { try{return Double.parseDouble(f.getText());}catch(Exception e){return 0;}}

    private void openFile() {
        JFileChooser c = new JFileChooser();
        if(c.showOpenDialog(this)==JFileChooser.APPROVE_OPTION) {
            try { File f=c.getSelectedFile(); canvas.setImage(f.getName().toLowerCase().endsWith(".ppm")?PPMReader.readPPM(f):ImageIO.read(f)); }
            catch(Exception ex) { JOptionPane.showMessageDialog(this,"Err:"+ex.getMessage()); }
        }
    }
    private void saveFile() {
        JFileChooser c = new JFileChooser();
        if(canvas.getLoadedImage()!=null && c.showSaveDialog(this)==JFileChooser.APPROVE_OPTION)
            try{ImageIO.write(canvas.getLoadedImage(),"jpg",c.getSelectedFile());}catch(IOException e){}
    }
    public static void main(String[] args) { SwingUtilities.invokeLater(GrafikEditor::new); }
}

class MyCanvas extends JPanel {
    public enum Mode { NONE, BEZIER, REGION_GROWING }
    private List<ColoredShape> shapes = new ArrayList<>();
    private List<Point2D> bezierPoints = new ArrayList<>();
    private BufferedImage loadedImage = null;
    private Color currentColor = Color.BLACK;
    private Mode currentMode = Mode.NONE;
    private boolean showColorModels = false;

    public MyCanvas() {
        setBackground(Color.WHITE);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (currentMode == Mode.BEZIER) {
                    bezierPoints.add(e.getPoint()); repaint();
                } else if (currentMode == Mode.REGION_GROWING) {
                    if(loadedImage != null) applyRegionGrowing(e.getX(), e.getY());
                } else {
                    for(int i=shapes.size()-1; i>=0; i--) if(shapes.get(i).shape.getBounds2D().contains(e.getPoint())) {
                        shapes.get(i).color=currentColor; repaint(); break;
                    }
                }
            }
        });
    }

    public void setImage(BufferedImage img) { this.loadedImage = img; setPreferredSize(new Dimension(img!=null?img.getWidth()+450:1200,900)); revalidate(); repaint(); }
    public BufferedImage getLoadedImage() { return loadedImage; }
    public void addShape(Shape s) { shapes.add(new ColoredShape(s, currentColor)); repaint(); }
    public void setCurrentColor(Color c) { this.currentColor = c; }
    public void setMode(Mode m) { this.currentMode = m; }
    public void setShowColorModels(boolean b) { this.showColorModels = b; repaint(); }
    
    // YENİ: Temizleme Fonksiyonu
    public void clearCanvas() {
        shapes.clear();
        bezierPoints.clear();
        loadedImage = null;
        currentMode = Mode.NONE;
        repaint();
    }
    public void clearBezier() { bezierPoints.clear(); repaint(); }

    // --- Transforms ---
    public void applyTranslation(double tx, double ty) { transformAll(AffineTransform.getTranslateInstance(tx, ty)); }
    public void applyRotation(double deg) { transformAll(AffineTransform.getRotateInstance(Math.toRadians(deg))); }
    public void applyScaling(double s) { transformAll(AffineTransform.getScaleInstance(s, s)); }
    private void transformAll(AffineTransform at) {
        for(ColoredShape cs: shapes) cs.shape = at.createTransformedShape(cs.shape);
        for(int i=0; i<bezierPoints.size(); i++) { Point2D p=new Point2D.Double(); at.transform(bezierPoints.get(i), p); bezierPoints.set(i, p); }
        repaint();
    }

    // --- Region Growing ---
    public void applyRegionGrowing(int startX, int startY) {
        if(loadedImage == null || startX >= loadedImage.getWidth() || startY >= loadedImage.getHeight()) return;
        int width = loadedImage.getWidth();
        int height = loadedImage.getHeight();
        boolean[][] visited = new boolean[width][height];
        Stack<Point> stack = new Stack<>();
        Color targetColor = new Color(loadedImage.getRGB(startX, startY));
        stack.push(new Point(startX, startY));
        int threshold = 40; 
        Color highlightColor = Color.GREEN;
        while(!stack.isEmpty()) {
            Point p = stack.pop();
            int x = p.x; int y = p.y;
            if(x < 0 || x >= width || y < 0 || y >= height || visited[x][y]) continue;
            Color c = new Color(loadedImage.getRGB(x, y));
            double dist = Math.abs(c.getRed()-targetColor.getRed()) + Math.abs(c.getGreen()-targetColor.getGreen()) + Math.abs(c.getBlue()-targetColor.getBlue());
            if(dist < threshold) {
                visited[x][y] = true;
                loadedImage.setRGB(x, y, highlightColor.getRGB());
                stack.push(new Point(x+1, y)); stack.push(new Point(x-1, y));
                stack.push(new Point(x, y+1)); stack.push(new Point(x, y-1));
            }
        }
        repaint();
        JOptionPane.showMessageDialog(this, "Region Growing Completed!");
    }

    // --- Filters & Ops ---
    public void applyConvolution(float[] kernel) {
        if(loadedImage==null) return;
        int w=loadedImage.getWidth(), h=loadedImage.getHeight();
        BufferedImage res = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for(int y=1; y<h-1; y++) for(int x=1; x<w-1; x++) {
            float r=0,g=0,b=0;
            for(int j=-1; j<=1; j++) for(int i=-1; i<=1; i++) {
                Color c = new Color(loadedImage.getRGB(x+i, y+j));
                float k = kernel[(j+1)*3+(i+1)];
                r+=c.getRed()*k; g+=c.getGreen()*k; b+=c.getBlue()*k;
            }
            res.setRGB(x,y, new Color(clamp((int)r), clamp((int)g), clamp((int)b)).getRGB());
        }
        loadedImage = res; repaint();
    }
    public void applyMedianFilter() {
        if(loadedImage==null) return;
        int w=loadedImage.getWidth(), h=loadedImage.getHeight();
        BufferedImage res = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        int[] R=new int[9], G=new int[9], B=new int[9];
        for(int y=1; y<h-1; y++) for(int x=1; x<w-1; x++) {
            int k=0;
            for(int j=-1; j<=1; j++) for(int i=-1; i<=1; i++) {
                Color c = new Color(loadedImage.getRGB(x+i, y+j));
                R[k]=c.getRed(); G[k]=c.getGreen(); B[k]=c.getBlue(); k++;
            }
            Arrays.sort(R); Arrays.sort(G); Arrays.sort(B);
            res.setRGB(x,y, new Color(R[4], G[4], B[4]).getRGB());
        }
        loadedImage = res; repaint();
    }
    public void applyDilation() { applyMorphology(true); }
    public void applyErosion() { applyMorphology(false); }
    private void applyMorphology(boolean isDilation) {
        if(loadedImage==null) return;
        int w=loadedImage.getWidth(), h=loadedImage.getHeight();
        BufferedImage res = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for(int y=1; y<h-1; y++) for(int x=1; x<w-1; x++) {
            int bestR = isDilation ? 0 : 255;
            int bestG = isDilation ? 0 : 255;
            int bestB = isDilation ? 0 : 255;
            for(int j=-1; j<=1; j++) for(int i=-1; i<=1; i++) {
                Color c = new Color(loadedImage.getRGB(x+i, y+j));
                if(isDilation) {
                    if(c.getRed() > bestR) bestR = c.getRed();
                    if(c.getGreen() > bestG) bestG = c.getGreen();
                    if(c.getBlue() > bestB) bestB = c.getBlue();
                } else {
                    if(c.getRed() < bestR) bestR = c.getRed();
                    if(c.getGreen() < bestG) bestG = c.getGreen();
                    if(c.getBlue() < bestB) bestB = c.getBlue();
                }
            }
            res.setRGB(x, y, new Color(bestR, bestG, bestB).getRGB());
        }
        loadedImage = res; repaint();
    }

    public void applyNegative() { processPixels((r,g,b)->new int[]{255-r, 255-g, 255-b}); }
    public void applyGrayscale() { processPixels((r,g,b)->{int y=(int)(0.299*r+0.587*g+0.114*b); return new int[]{y,y,y};}); }
    public void changeBrightness(int v) { processPixels((r,g,b)->new int[]{r+v, g+v, b+v}); }

    public void applyBinarization(int t) { processPixels((r,g,b)->{int y=(int)(0.299*r+0.587*g+0.114*b); int v=(y<t)?0:255; return new int[]{v,v,v};}); }
    public void applyOtsuBinarization() {
        if(loadedImage==null)return;
        int[] h=hist(); int t=loadedImage.getWidth()*loadedImage.getHeight();
        float sum=0; for(int i=0;i<256;i++) sum+=i*h[i];
        float sumB=0; int wB=0; float max=0; int th=0;
        for(int i=0;i<256;i++){
            wB+=h[i]; if(wB==0)continue; int wF=t-wB; if(wF==0)break;
            sumB+=i*h[i]; float mB=sumB/wB, mF=(sum-sumB)/wF;
            float var=wB*wF*(mB-mF)*(mB-mF); if(var>max){max=var; th=i;}
        }
        applyBinarization(th); JOptionPane.showMessageDialog(this,"Otsu Threshold:"+th);
    }
    public void applyHistogramStretching() {
        int[] h=hist(); int min=0, max=255;
        for(int i=0;i<256;i++)if(h[i]>0){min=i;break;} for(int i=255;i>=0;i--)if(h[i]>0){max=i;break;}
        if(max>min){ int finalMin=min, finalMax=max; processPixels((r,g,b)->new int[]{clamp((r-finalMin)*255/(finalMax-finalMin)), clamp((g-finalMin)*255/(finalMax-finalMin)), clamp((b-finalMin)*255/(finalMax-finalMin))});}
    }
    public void applyHistogramEqualization() {
        int[] h=hist(); int[] cdf=new int[256]; cdf[0]=h[0]; for(int i=1;i<256;i++)cdf[i]=cdf[i-1]+h[i];
        int t=loadedImage.getWidth()*loadedImage.getHeight();
        processPixels((r,g,b)->new int[]{cdf[r]*255/t, cdf[g]*255/t, cdf[b]*255/t});
    }

    private int[] hist() {
        int[] h=new int[256]; if(loadedImage==null)return h;
        for(int y=0;y<loadedImage.getHeight();y++)for(int x=0;x<loadedImage.getWidth();x++){
            Color c=new Color(loadedImage.getRGB(x,y)); h[(int)(0.299*c.getRed()+0.587*c.getGreen()+0.114*c.getBlue())]++;
        } return h;
    }
    private void processPixels(PixelOp op) {
        if(loadedImage==null)return;
        for(int y=0;y<loadedImage.getHeight();y++)for(int x=0;x<loadedImage.getWidth();x++){
            Color c=new Color(loadedImage.getRGB(x,y)); int[] n=op.apply(c.getRed(),c.getGreen(),c.getBlue());
            loadedImage.setRGB(x,y,new Color(clamp(n[0]),clamp(n[1]),clamp(n[2])).getRGB());
        } repaint();
    }
    private int clamp(int v){return Math.max(0,Math.min(255,v));}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); Graphics2D g2=(Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if(loadedImage!=null) g2.drawImage(loadedImage, 0, 0, null);
        g2.setStroke(new BasicStroke(2f));
        for(ColoredShape cs:shapes) { g2.setColor(cs.color); g2.draw(cs.shape); }
        drawBezier(g2); 
        if(showColorModels) drawColorModels(g2);
    }
    private void drawBezier(Graphics2D g2) {
        if(bezierPoints.isEmpty())return;
        g2.setColor(Color.GRAY); for(int i=0;i<bezierPoints.size()-1;i++) g2.drawLine((int)bezierPoints.get(i).getX(),(int)bezierPoints.get(i).getY(),(int)bezierPoints.get(i+1).getX(),(int)bezierPoints.get(i+1).getY());
        g2.setColor(Color.BLUE); for(Point2D p:bezierPoints)g2.fillOval((int)p.getX()-3,(int)p.getY()-3,6,6);
        if(bezierPoints.size()>=3){
            g2.setColor(Color.RED); GeneralPath p=new GeneralPath(); p.moveTo(bezierPoints.get(0).getX(), bezierPoints.get(0).getY());
            int n=bezierPoints.size()-1;
            for(double t=0;t<=1;t+=0.01){
                double x=0,y=0; for(int i=0;i<=n;i++){ double b=comb(n,i)*Math.pow(1-t,n-i)*Math.pow(t,i); x+=b*bezierPoints.get(i).getX(); y+=b*bezierPoints.get(i).getY(); } p.lineTo(x,y);
            } g2.draw(p);
        }
    }
    private long comb(int n,int k){long r=1;for(int i=1;i<=k;i++)r=r*(n-i+1)/i;return r;}

    private void drawColorModels(Graphics2D g2) {
        int sx=loadedImage!=null?loadedImage.getWidth()+50:50, sy=50, sz=80;
        g2.setColor(Color.BLACK); g2.drawString("Task 3: RGB Cube",sx,sy-15);
        g2.setColor(Color.LIGHT_GRAY); g2.drawRect(sx+20,sy-10,sz,sz); g2.setColor(Color.BLACK); g2.drawRect(sx,sy+10,sz,sz);
        g2.drawLine(sx,sy+10,sx+20,sy-10); g2.drawLine(sx+sz,sy+10,sx+sz+20,sy-10); g2.drawLine(sx,sy+10+sz,sx+20,sy-10+sz); g2.drawLine(sx+sz,sy+10+sz,sx+sz+20,sy-10+sz);
        drawNode(g2,sx,sy+10,Color.RED,"R"); drawNode(g2,sx+sz+20,sy-10,Color.BLUE,"B"); drawNode(g2,sx+20,sy-10+sz,Color.GREEN,"G");
        int cy=sy+200; g2.setColor(Color.BLACK); g2.drawString("Task 3: HSV Cone",sx,cy-15);
        for(int i=0;i<360;i++){g2.setColor(Color.getHSBColor(i/360f,1f,1f)); g2.fillArc(sx,cy,100,40,i,2);}
        g2.setColor(Color.DARK_GRAY); g2.drawLine(sx,cy+20,sx+50,cy+120); g2.drawLine(sx+100,cy+20,sx+50,cy+120);
        if(loadedImage!=null){
            int hy=cy+180; int[] h=hist(); int max=Arrays.stream(h).max().orElse(1);
            g2.setColor(Color.BLACK); g2.drawString("Task 5: Histogram",sx,hy-10); g2.drawRect(sx,hy,256,100);
            g2.setColor(Color.GRAY); for(int i=0;i<256;i++)g2.drawLine(sx+i,hy+100,sx+i,hy+100-(h[i]*100/max));
        }
    }
    private void drawNode(Graphics2D g,int x,int y,Color c,String t){g.setColor(c);g.fillRect(x-4,y-4,8,8);g.setColor(Color.BLACK);g.drawRect(x-4,y-4,8,8);g.drawString(t,x+6,y+6);}
    interface PixelOp{int[] apply(int r,int g,int b);}
    private static class ColoredShape{Shape shape; Color color; ColoredShape(Shape s,Color c){shape=s;color=c;}}
}

class PPMReader {
    public static BufferedImage readPPM(File f) throws Exception {
        BufferedInputStream i=new BufferedInputStream(new FileInputStream(f));
        String m=tok(i); if(!m.equals("P3")&&!m.equals("P6"))throw new Exception("Bad PPM");
        int w=Integer.parseInt(tok(i)), h=Integer.parseInt(tok(i)), max=Integer.parseInt(tok(i));
        BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        if(m.equals("P3")){Scanner s=new Scanner(i);for(int k=0;k<w*h;k++)img.setRGB(k%w,k/w,(scl(s.nextInt(),max)<<16)|(scl(s.nextInt(),max)<<8)|scl(s.nextInt(),max));}
        else{for(int k=0;k<w*h;k++)img.setRGB(k%w,k/w,(scl(i.read(),max)<<16)|(scl(i.read(),max)<<8)|scl(i.read(),max));}
        i.close(); return img;
    }
    private static String tok(InputStream i)throws IOException{StringBuilder s=new StringBuilder();int b;while((b=i.read())!=-1&&Character.isWhitespace(b));if(b!=-1){s.append((char)b);while((b=i.read())!=-1&&!Character.isWhitespace(b))s.append((char)b);}return s.toString();}
    private static int scl(int v,int m){return v*255/m;}
}