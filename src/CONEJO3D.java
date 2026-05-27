// ==========================================================
// PROYECTO FINAL GRAFICACION
// MUNDO DEL CONEJITO
// OPENGL + JAVA + JOGL
// ==========================================================

import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLJPanel;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.util.FPSAnimator;
import com.jogamp.opengl.util.gl2.GLUT;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class CONEJO3D implements GLEventListener, KeyListener {

    // ======================================================
    // OBJETOS OPENGL
    // ======================================================

    GLU glu = new GLU();
    GLUT glut = new GLUT();

    // ======================================================
    // VARIABLES CAMARA
    // ======================================================

    float camAngle = 0;
    float camRadius = 25;
    float camHeight = 10;

    // ======================================================
    // VARIABLES CONEJITO
    // ======================================================

    float bunnyY = 0;
    float bunnyVelocity = 0;
    boolean bunnyJumping = false;

    // Movimiento brazos
    float leftArm = 0;
    float rightArm = 0;

    // Posicion conejo
    float bunnyX = 0;
    float bunnyZ = 0;

    // ======================================================
    // MAIN
    // ======================================================

    public static void main(String[] args) {

        GLProfile profile = GLProfile.getDefault();

        GLCapabilities capabilities =
                new GLCapabilities(profile);

        GLJPanel canvas =
                new GLJPanel(capabilities);

        CONEJO3D app =
                new CONEJO3D();

        canvas.addGLEventListener(app);

        canvas.addKeyListener(app);

        JFrame frame =
                new JFrame("Conejo 3D");

        frame.setSize(1280,720);

        frame.add(canvas);

        frame.setVisible(true);

        frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        FPSAnimator animator =
                new FPSAnimator(canvas,60);

        animator.start();

        canvas.requestFocusInWindow();
    }

    // ======================================================
    // INIT
    // ======================================================

    @Override
    public void init(GLAutoDrawable drawable) {

        GL2 gl = drawable.getGL().getGL2();

        gl.glEnable(GL2.GL_DEPTH_TEST);

        gl.glEnable(GL2.GL_NORMALIZE);

        gl.glEnable(GL2.GL_COLOR_MATERIAL);

        gl.glEnable(GL2.GL_BLEND);

        gl.glBlendFunc(
                GL2.GL_SRC_ALPHA,
                GL2.GL_ONE_MINUS_SRC_ALPHA
        );

        // ==================================================
        // ILUMINACION
        // ==================================================

        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_LIGHT0);

        float[] lightPos = {
                15f,
                20f,
                15f,
                1f
        };

        float[] ambient = {
                0.6f,
                0.6f,
                0.6f,
                1f
        };

        float[] diffuse = {
                1f,
                1f,
                1f,
                1f
        };

        float[] specular = {
                1f,
                1f,
                1f,
                1f
        };

        gl.glLightfv(
                GL2.GL_LIGHT0,
                GL2.GL_POSITION,
                lightPos,
                0
        );

        gl.glLightfv(
                GL2.GL_LIGHT0,
                GL2.GL_AMBIENT,
                ambient,
                0
        );

        gl.glLightfv(
                GL2.GL_LIGHT0,
                GL2.GL_DIFFUSE,
                diffuse,
                0
        );

        gl.glLightfv(
                GL2.GL_LIGHT0,
                GL2.GL_SPECULAR,
                specular,
                0
        );

        // ==================================================
        // COLOR FONDO
        // ==================================================

        gl.glClearColor(
                1.0f,
                0.82f,
                0.88f,
                1
        );
    }

    // ======================================================
    // DISPLAY
    // ======================================================

    @Override
    public void display(GLAutoDrawable drawable) {

        GL2 gl = drawable.getGL().getGL2();

        gl.glClear(
                GL2.GL_COLOR_BUFFER_BIT |
                        GL2.GL_DEPTH_BUFFER_BIT
        );

        gl.glLoadIdentity();

        // ==================================================
        // FISICA SALTO
        // ==================================================

        if(bunnyJumping) {

            bunnyY += bunnyVelocity;

            bunnyVelocity -= 0.015f;

            if(bunnyY <= 0) {

                bunnyY = 0;

                bunnyJumping = false;
            }
        }

        // ==================================================
        // LIMITES CAMARA
        // ==================================================

        camRadius = Math.max(8, camRadius);
        camHeight = Math.max(2, camHeight);

        // ==================================================
        // CAMARA ORBITAL
        // ==================================================

        float camX =
                (float)(Math.sin(
                        Math.toRadians(camAngle)
                ) * camRadius);

        float camZ =
                (float)(Math.cos(
                        Math.toRadians(camAngle)
                ) * camRadius);

        glu.gluLookAt(
                camX,
                camHeight,
                camZ,

                0,
                0,
                0,

                0,
                1,
                0
        );

        // ==================================================
        // ESCENARIO
        // ==================================================

        drawSky(gl);

        drawSun(gl);

        drawWater(gl);

        drawFloor(gl);

        // ==================================================
        // SOMBRAS ARBOLES
        // ==================================================

        drawShadow(gl,-12,-10,2.2f,1.2f);
        drawShadow(gl,12,-12,2.2f,1.2f);
        drawShadow(gl,-18,-18,3f,2f);
        drawShadow(gl,18,-18,3f,2f);

        // ==================================================
        // ARBOLES
        // ==================================================

        drawCherryTree(gl,-12,-10);
        drawCherryTree(gl,12,-12);
        drawCherryTree(gl,-18,-18);
        drawCherryTree(gl,18,-18);

        // ==================================================
        // SOMBRA CONEJO
        // ==================================================

        drawShadow(
                gl,
                bunnyX,
                bunnyZ,
                1.8f,
                1.3f
        );

        // ==================================================
        // CONEJITO
        // ==================================================

        gl.glPushMatrix();

        gl.glTranslatef(
                bunnyX,
                -3.8f + bunnyY,
                bunnyZ
        );

        gl.glScalef(
                2.2f,
                2.2f,
                2.2f
        );

        drawBunny(gl);

        gl.glPopMatrix();

        // ==================================================
        // TEXTO
        // ==================================================

        drawText(gl,"CONTROLES",20,680);
        drawText(gl,"Q / A = Manita Izquierda",20,650);
        drawText(gl,"W / S = Manita Derecha",20,620);
        drawText(gl,"SPACE = Saltar",20,590);
        drawText(gl,"FLECHAS = Mover Conejo",20,560);
        drawText(gl,"J / L = Girar Camara",20,530);
        drawText(gl,"I / K = Altura Camara",20,500);
        drawText(gl,"U / O = Zoom",20,470);

        gl.glFlush();
    }

    // ======================================================
    // RESHAPE
    // ======================================================

    @Override
    public void reshape(GLAutoDrawable drawable,
                        int x,
                        int y,
                        int width,
                        int height) {

        GL2 gl = drawable.getGL().getGL2();

        if(height <= 0)
            height = 1;

        float aspect =
                (float) width / height;

        gl.glMatrixMode(GL2.GL_PROJECTION);

        gl.glLoadIdentity();

        glu.gluPerspective(
                45,
                aspect,
                1,
                100
        );

        gl.glMatrixMode(GL2.GL_MODELVIEW);
    }

    @Override
    public void dispose(GLAutoDrawable drawable) {}

    // ======================================================
    // CIELO
    // ======================================================

    void drawSky(GL2 gl) {

        gl.glDisable(GL2.GL_LIGHTING);
        gl.glDisable(GL2.GL_DEPTH_TEST);

        gl.glBegin(GL2.GL_QUADS);

        gl.glColor3f(
                1.0f,
                0.78f,
                0.88f
        );

        gl.glVertex3f(-100,50,-50);
        gl.glVertex3f(100,50,-50);

        gl.glColor3f(
                1.0f,
                0.88f,
                0.78f
        );

        gl.glVertex3f(100,-10,-50);
        gl.glVertex3f(-100,-10,-50);

        gl.glEnd();

        gl.glEnable(GL2.GL_DEPTH_TEST);
        gl.glEnable(GL2.GL_LIGHTING);
    }

    // ======================================================
    // SOL
    // ======================================================

    void drawSun(GL2 gl) {

        gl.glPushMatrix();

        gl.glDisable(GL2.GL_LIGHTING);

        gl.glTranslatef(0,10,-35);

        gl.glColor3f(
                1.0f,
                0.95f,
                0.8f
        );

        glut.glutSolidSphere(
                3,
                50,
                50
        );

        gl.glEnable(GL2.GL_LIGHTING);

        gl.glPopMatrix();
    }

    // ======================================================
    // AGUA
    // ======================================================

    void drawWater(GL2 gl) {

        gl.glDisable(GL2.GL_LIGHTING);

        gl.glPushMatrix();

        gl.glTranslatef(0,-6.1f,-40);

        gl.glBegin(GL2.GL_QUADS);

        gl.glColor4f(
                1.0f,
                0.65f,
                0.85f,
                0.6f
        );

        gl.glVertex3f(-50,0,-50);
        gl.glVertex3f(50,0,-50);

        gl.glColor4f(
                0.85f,
                0.7f,
                1.0f,
                0.6f
        );

        gl.glVertex3f(50,0,50);
        gl.glVertex3f(-50,0,50);

        gl.glEnd();

        gl.glPopMatrix();

        gl.glEnable(GL2.GL_LIGHTING);
    }

    // ======================================================
    // SUELO
    // ======================================================

    void drawFloor(GL2 gl) {

        gl.glPushMatrix();

        gl.glTranslatef(0,-6,0);

        gl.glColor3f(
                0.72f,
                0.56f,
                0.60f
        );

        gl.glScalef(30,0.5f,30);

        glut.glutSolidCube(1);

        gl.glPopMatrix();
    }

    // ======================================================
    // ARBOLES
    // ======================================================

    void drawCherryTree(GL2 gl,
                        float x,
                        float z) {

        gl.glPushMatrix();

        gl.glTranslatef(x,-6,z);

        // TRONCO
        gl.glColor3f(
                0.4f,
                0.2f,
                0.1f
        );

        gl.glPushMatrix();

        gl.glTranslatef(0,2,0);

        gl.glScalef(0.8f,4f,0.8f);

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        // COPA
        gl.glColor3f(
                1.0f,
                0.75f,
                0.88f
        );

        gl.glPushMatrix();

        gl.glTranslatef(0,5,0);

        glut.glutSolidSphere(
                2.2,
                30,
                30
        );

        gl.glPopMatrix();

        gl.glPopMatrix();
    }

    // ======================================================
    // CONEJITO
    // ======================================================

    void drawBunny(GL2 gl) {

        gl.glPushMatrix();

        // ==================================================
        // MATERIAL BRILLOSO
        // ==================================================

        float[] specular = {
                1f,
                1f,
                1f,
                1f
        };

        float[] shininess = {
                80f
        };

        gl.glMaterialfv(
                GL2.GL_FRONT,
                GL2.GL_SPECULAR,
                specular,
                0
        );

        gl.glMaterialfv(
                GL2.GL_FRONT,
                GL2.GL_SHININESS,
                shininess,
                0
        );

        // ==================================================
        // CUERPO
        // ==================================================

        gl.glColor3f(
                1.0f,
                0.95f,
                0.98f
        );

        gl.glPushMatrix();

        gl.glScalef(
                1.4f,
                1.2f,
                1.1f
        );

        glut.glutSolidSphere(
                1,
                60,
                60
        );

        gl.glPopMatrix();

        // ==================================================
        // CABEZA
        // ==================================================

        gl.glPushMatrix();

        gl.glTranslatef(
                0,
                1.5f,
                0
        );

        glut.glutSolidSphere(
                1,
                60,
                60
        );

        gl.glPopMatrix();

        // ==================================================
        // OREJA IZQ
        // ==================================================

        gl.glPushMatrix();

        gl.glTranslatef(
                -0.45f,
                3.0f,
                0
        );

        gl.glRotatef(
                -10,
                0,
                0,
                1
        );

        gl.glColor3f(
                1.0f,
                0.95f,
                0.98f
        );

        gl.glPushMatrix();

        gl.glScalef(
                0.4f,
                1.8f,
                0.4f
        );

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        gl.glColor3f(
                1.0f,
                0.72f,
                0.82f
        );

        gl.glPushMatrix();

        gl.glTranslatef(
                0,
                0.1f,
                0.21f
        );

        gl.glScalef(
                0.18f,
                1.2f,
                0.05f
        );

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        gl.glPopMatrix();

        // ==================================================
        // OREJA DER
        // ==================================================

        gl.glPushMatrix();

        gl.glTranslatef(
                0.45f,
                3.0f,
                0
        );

        gl.glRotatef(
                10,
                0,
                0,
                1
        );

        gl.glColor3f(
                1.0f,
                0.95f,
                0.98f
        );

        gl.glPushMatrix();

        gl.glScalef(
                0.4f,
                1.8f,
                0.4f
        );

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        gl.glColor3f(
                1.0f,
                0.72f,
                0.82f
        );

        gl.glPushMatrix();

        gl.glTranslatef(
                0,
                0.1f,
                0.21f
        );

        gl.glScalef(
                0.18f,
                1.2f,
                0.05f
        );

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        gl.glPopMatrix();

        // ==================================================
        // MANITA IZQ
        // ==================================================

        gl.glColor3f(
                1.0f,
                0.95f,
                0.98f
        );

        gl.glPushMatrix();

        gl.glTranslatef(
                -1.5f,
                0.4f,
                0
        );

        gl.glRotatef(
                leftArm,
                1,
                0,
                0
        );

        gl.glTranslatef(
                0,
                -0.5f,
                0
        );

        gl.glScalef(
                0.35f,
                1.1f,
                0.35f
        );

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        // ==================================================
        // MANITA DER
        // ==================================================

        gl.glPushMatrix();

        gl.glTranslatef(
                1.5f,
                0.4f,
                0
        );

        gl.glRotatef(
                rightArm,
                1,
                0,
                0
        );

        gl.glTranslatef(
                0,
                -0.5f,
                0
        );

        gl.glScalef(
                0.35f,
                1.1f,
                0.35f
        );

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        // ==================================================
        // PATITAS
        // ==================================================

        gl.glPushMatrix();

        gl.glTranslatef(
                -0.5f,
                -1.0f,
                0
        );

        gl.glScalef(
                0.45f,
                0.7f,
                0.45f
        );

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        gl.glPushMatrix();

        gl.glTranslatef(
                0.5f,
                -1.0f,
                0
        );

        gl.glScalef(
                0.45f,
                0.7f,
                0.45f
        );

        glut.glutSolidCube(1);

        gl.glPopMatrix();

        // ==================================================
        // OJOS
        // ==================================================

        gl.glColor3f(0,0,0);

        gl.glPushMatrix();

        gl.glTranslatef(
                -0.25f,
                1.6f,
                0.9f
        );

        glut.glutSolidSphere(
                0.09,
                20,
                20
        );

        gl.glPopMatrix();

        gl.glPushMatrix();

        gl.glTranslatef(
                0.25f,
                1.6f,
                0.9f
        );

        glut.glutSolidSphere(
                0.09,
                20,
                20
        );

        gl.glPopMatrix();

        // ==================================================
        // NARIZ
        // ==================================================

        gl.glColor3f(
                1.0f,
                0.7f,
                0.8f
        );

        gl.glPushMatrix();

        gl.glTranslatef(
                0,
                1.3f,
                0.95f
        );

        glut.glutSolidSphere(
                0.07,
                20,
                20
        );

        gl.glPopMatrix();

        gl.glPopMatrix();
    }

    // ======================================================
    // SOMBRA
    // ======================================================

    void drawShadow(GL2 gl,
                    float x,
                    float z,
                    float sizeX,
                    float sizeZ) {

        gl.glDisable(GL2.GL_LIGHTING);

        gl.glPushMatrix();

        gl.glTranslatef(
                x,
                -5.75f,
                z
        );

        gl.glColor4f(
                0.1f,
                0.05f,
                0.08f,
                0.45f
        );

        gl.glScalef(
                sizeX,
                0.01f,
                sizeZ
        );

        glut.glutSolidSphere(
                1,
                30,
                30
        );

        gl.glPopMatrix();

        gl.glEnable(GL2.GL_LIGHTING);
    }

    // ======================================================
    // TEXTO
    // ======================================================

    void drawText(GL2 gl,
                  String text,
                  int x,
                  int y) {

        gl.glMatrixMode(GL2.GL_PROJECTION);

        gl.glPushMatrix();

        gl.glLoadIdentity();

        gl.glOrtho(
                0,
                1280,
                0,
                720,
                -1,
                1
        );

        gl.glMatrixMode(GL2.GL_MODELVIEW);

        gl.glPushMatrix();

        gl.glLoadIdentity();

        gl.glDisable(GL2.GL_DEPTH_TEST);
        gl.glDisable(GL2.GL_LIGHTING);

        gl.glColor3f(1,1,1);

        gl.glRasterPos2i(x,y);

        for(char c : text.toCharArray()) {

            glut.glutBitmapCharacter(
                    GLUT.BITMAP_HELVETICA_18,
                    c
            );
        }

        gl.glEnable(GL2.GL_DEPTH_TEST);
        gl.glEnable(GL2.GL_LIGHTING);

        gl.glPopMatrix();

        gl.glMatrixMode(GL2.GL_PROJECTION);

        gl.glPopMatrix();

        gl.glMatrixMode(GL2.GL_MODELVIEW);
    }

    // ======================================================
    // CONTROLES
    // ======================================================

    @Override
    public void keyPressed(KeyEvent e) {

        switch(e.getKeyCode()) {

            // MANITA IZQ
            case KeyEvent.VK_Q:
                leftArm += 5;
                break;

            case KeyEvent.VK_A:
                leftArm -= 5;
                break;

            // MANITA DER
            case KeyEvent.VK_W:
                rightArm += 5;
                break;

            case KeyEvent.VK_S:
                rightArm -= 5;
                break;

            // MOVIMIENTO
            case KeyEvent.VK_LEFT:
                bunnyX -= 0.5f;
                break;

            case KeyEvent.VK_RIGHT:
                bunnyX += 0.5f;
                break;

            case KeyEvent.VK_UP:
                bunnyZ -= 0.5f;
                break;

            case KeyEvent.VK_DOWN:
                bunnyZ += 0.5f;
                break;

            // CAMARA
            case KeyEvent.VK_J:
                camAngle -= 5;
                break;

            case KeyEvent.VK_L:
                camAngle += 5;
                break;

            case KeyEvent.VK_I:
                camHeight += 1;
                break;

            case KeyEvent.VK_K:
                camHeight -= 1;
                break;

            case KeyEvent.VK_U:
                camRadius -= 1;
                break;

            case KeyEvent.VK_O:
                camRadius += 1;
                break;

            // SALTO
            case KeyEvent.VK_SPACE:

                if(!bunnyJumping) {

                    bunnyJumping = true;

                    bunnyVelocity = 0.28f;
                }

                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}
}