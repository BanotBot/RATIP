
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */


/*
    getLocation() - Gets the location of this component in the form of a point specifying the component's top-left corner. The location will be relative to the parent's coordinate space.

*/

package com.bes4re.IP;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.imageio.ImageIO;

class ui{
    private final JFrame frame;
    private final JLabel labelImage,labelTitle,labelurl,currentIPlbl;
    private static JLabel iptext;
    private final JTextField url;
    private final BufferedImage icon;
    private final JButton button;
    
    private final JPanel titlebar,main,footer;
    
    private static int mouseX,mouseY;
    
    public ui() throws IOException{
        this.icon = iconLoader();
        
        frame = new JFrame("RAT IP");
        frame.setPreferredSize(new Dimension(frame.getWidth(),10));
        frame.setBackground(Color.red);
        frame.setUndecorated(false);
        
        titlebar = new JPanel();
        titlebar.setBackground(Color.red);
        titlebar.setPreferredSize(new Dimension(frame.getWidth(),40));
        
        footer = new JPanel();
        footer.setBackground(Color.red);
        footer.setPreferredSize(new Dimension(frame.getWidth(),40));
        
        main = new JPanel();
        main.setBackground(Color.white);
        draggableFrame();
        
        {
            //Image in label
            ImageIcon imagelabel = new ImageIcon("G:\\Java\\SystemProjects\\src\\main\\java\\com\\bes4re\\IP\\img\\rat-ip.png");
            Image imageresized = imagelabel.getImage().getScaledInstance(150,150,Image.SCALE_SMOOTH);
            ImageIcon resized = new ImageIcon(imageresized);
            labelImage= new JLabel(resized);
            labelImage.setBounds(10,10,150,150);

            labelTitle = new JLabel("Rat IP");
            labelTitle.setFont(new Font("Tahoma",Font.BOLD,50));
            labelTitle.setBounds(160,15,200,150);
            labelTitle.setForeground(Color.red);
        }
        
        {
            labelurl = new JLabel("Url :");
            labelurl.setFont(new Font("Tahoma",Font.PLAIN,13));
            
            //enter site
            url = new JTextField();
            url.setBounds(170,170,220,40);
            url.setFont(new Font("Tahoma",Font.PLAIN,13));
            url.setHorizontalAlignment(SwingConstants.CENTER);
        }
        
        {
            currentIPlbl = new JLabel("Current IP : ");
            currentIPlbl.setBounds(70,310,200,20);
            currentIPlbl.setFont(new Font("Tahoma",Font.BOLD,17));
            currentIPlbl.setForeground(Color.red);
            
            iptext = new JLabel();
            iptext.setBounds(100,340,600,20);
            iptext.setFont(new Font("Tahoma",Font.PLAIN,15));
            iptext.setForeground(Color.red);
            iptext.setOpaque(false);
            iptext.setBorder(null);
        }
        
        {
            //Button
            button = new JButton("Show IP");
            button.setBounds(225,240,100,40);
            button.setFont(new Font("Tahoma",Font.PLAIN,18));
            button.setForeground(Color.white);
            button.setBackground(Color.gray);
            button.setBorder(BorderFactory.createLineBorder(Color.white,3));
            
            button.addActionListener((e)->{
                String site = url.getText();
                try {
                    logic log = new logic();
                    log.checkInputtedSite(site);
                } catch (IOException | UnknownHostAddress ex) {
                    Logger.getLogger(ui.class.getName()).log(Level.SEVERE, null, ex);
                }
            });
        }
        
        frame.add(labelTitle);
        frame.add(labelImage);
        frame.add(url);
        frame.add(labelurl);
        frame.add(button);
        frame.add(currentIPlbl);
        
        frame.add(iptext);
        frame.setIconImage(icon);
        
        frame.setSize(600,500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        frame.setLayout(new BorderLayout());
        frame.add(titlebar,BorderLayout.NORTH);
        frame.add(main,BorderLayout.CENTER);
        frame.add(footer,BorderLayout.SOUTH);
        
        frame.setVisible(true);
        
    }
    
    private BufferedImage iconLoader() throws IOException{
        BufferedImage image = ImageIO.read(new File("G:\\Java\\SystemProjects\\src\\main\\java\\com\\bes4re\\IP\\img\\rat-ip.ico"));
        return image;
    }
    
    private void draggableFrame(){
        
        //MOUSE CLICK MOVEMENT
        frame.getContentPane().addMouseListener(new MouseAdapter(){
            @Override
            public void mousePressed(MouseEvent e){
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });
        
        // MOUSE DRAGGED MOVEMENT
        frame.getContentPane().addMouseListener(new MouseAdapter(){
            @Override
            public void mouseDragged(MouseEvent e){
                int x = frame.getLocation().x + e.getX() - mouseX;
                int y = frame.getLocation().y + e.getY() - mouseY;
                frame.setLocation(x,y);
            }
        });
    }
    
    public static void setIP(String website , String ip){
        iptext.setText("Website : " + website + " ip is => " + ip);
    }
}
        
class logic{
    private final JOptionPane pane;
    
    logic() throws IOException {
        this.pane = new JOptionPane();
    }
    
    protected void checkInputtedSite(String site) throws IOException, UnknownHostAddress{
        
        if (site.isEmpty()) {
            JOptionPane.showMessageDialog(pane," EMPTY URL INPUT ","WARNING",JOptionPane.ERROR_MESSAGE);
        }else if(!site.startsWith("https://")){
            JOptionPane.showMessageDialog(pane," INVALID URL ","WARNING",JOptionPane.ERROR_MESSAGE);
        }else{
            System.out.println("Connection : " + checkConnection(site));
            if (checkConnection(site)) {
                try {
                    String website = clearurl(site);
                    String ip = java.net.InetAddress.getByName(website).getHostAddress();
                    ui.setIP(website,ip);
                } catch (UnknownHostException e) {
                    throw new UnknownHostAddress("Unknown source Host Address");
                }
            }else{
               JOptionPane.showMessageDialog(pane,"Currently state offline","WARNING",JOptionPane.WARNING_MESSAGE);
            }
        }
    }
          
    private static boolean checkConnection(String site) throws IOException{
        System.out.println("Site : " + site);
        try {
            URL url = new URL(site);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            int responseCode = connection.getResponseCode();
            return (responseCode == 200);
        } catch (IOException e) {
            return false;
        }
    }
    
    private String clearurl(String site){
        site = site.stripIndent().replaceAll("https?://","");
        site = site.replaceAll("/$","");
        return site;
    }
}

//Exception control
class UnknownHostAddress extends Exception{
    public UnknownHostAddress(String message){
        super(message);
    }
}

public class RatIP {

    public static void main(String args[]) {
       EventQueue.invokeLater(()->{
           try {
               ui obj = new ui();
           } catch (IOException ex) {
               Logger.getLogger(RatIP.class.getName()).log(Level.SEVERE, null, ex);
           }
       });
    }
}


