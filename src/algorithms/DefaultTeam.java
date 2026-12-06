package algorithms;

import java.awt.Point;
import java.util.ArrayList;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class DefaultTeam {

  public ArrayList<Point> calculDominatingSet(ArrayList<Point> points, int edgeThreshold) {
    ArrayList<Point> D = glouton(points, edgeThreshold);   // partie 1 : solution de départ
    D = localSearch(points, D, edgeThreshold);              // partie 2 : on l'améliore
    return D;
  }

  // ---------- Partie 1 : glouton ----------
  private ArrayList<Point> glouton(ArrayList<Point> points, int t) {
    ArrayList<Point> rest = new ArrayList<Point>(points);
    ArrayList<Point> result = new ArrayList<Point>();
    while (!rest.isEmpty()) {
      Point best = rest.get(0);
      int bestDeg = neighbours(best, rest, t);
      for (Point p : rest) {
        int deg = neighbours(p, rest, t);
        if (deg > bestDeg) { bestDeg = deg; best = p; }
      }
      result.add(best);
      for (int i = 0; i < rest.size(); i++)
        if (rest.get(i).distance(best) <= t) { rest.remove(i); i--; }
    }
    return result;
  }

  public int neighbours(Point p, ArrayList<Point> points, int t) {
    int res = -1;
    for (Point q : points) if (p.distance(q) <= t) res++;
    return res;
  }

  // ---------- Partie 2 : local search naïf ----------
  private ArrayList<Point> localSearch(ArrayList<Point> points, ArrayList<Point> D, int t) {
    boolean improved = true;
    while (improved) {
      improved = false;

      // Règle k = 1 : enlever un sommet de D sans le remplacer
      for (int i = 0; i < D.size(); i++) {
        Point a = D.get(i);
        ArrayList<Point> others = new ArrayList<Point>(D);
        others.remove(i);
        if (lostPoints(points, others, a, null, t).isEmpty()) {
          D = others;
          improved = true;
          break;
        }
      }
      if (improved) continue;

      // Règle k = 2 : remplacer deux sommets a, b de D par un sommet extérieur v
      search:
      for (int i = 0; i < D.size(); i++) {
        for (int j = i + 1; j < D.size(); j++) {
          Point a = D.get(i), b = D.get(j);
          ArrayList<Point> others = new ArrayList<Point>(D);
          others.remove(b);
          others.remove(a);
          // les points qui ne seraient plus couverts si on retire a et b
          ArrayList<Point> lost = lostPoints(points, others, a, b, t);
          for (Point v : points) {
            if (D.contains(v)) continue;
            if (coversAll(v, lost, t)) {   // v couvre à lui seul tout ce qui est perdu
              others.add(v);
              D = others;
              improved = true;
              break search;                // on repart de zéro avec le nouveau D
            }
          }
        }
      }
    }
    return D;
  }

  // Points qui étaient couverts par a (ou b) et qui ne le sont plus par "others".
  // Les autres points ne peuvent pas devenir non couverts : ils n'étaient ni dans le disque de a ni dans celui de b.
  private ArrayList<Point> lostPoints(ArrayList<Point> points, ArrayList<Point> others,Point a, Point b, int t) {
    ArrayList<Point> lost = new ArrayList<Point>();
    for (Point p : points) {
      boolean nearRemoved = p.distance(a) <= t || (b != null && p.distance(b) <= t);
      if (!nearRemoved) continue;

      boolean covered = false;
      for (Point d : others) if (p.distance(d) <= t) { covered = true; break; }
      
      if (!covered) lost.add(p);
    }
    return lost;
  }

  private boolean coversAll(Point v, ArrayList<Point> pts, int t) {
    for (Point p : pts) if (v.distance(p) > t) return false;
    return true;
  }

  //FILE PRINTER
  private void saveToFile(String filename,ArrayList<Point> result){
    int index=0;
    try {
      while(true){
        BufferedReader input = new BufferedReader(new InputStreamReader(new FileInputStream(filename+Integer.toString(index)+".points")));
        try {
          input.close();
        } catch (IOException e) {
          System.err.println("I/O exception: unable to close "+filename+Integer.toString(index)+".points");
        }
        index++;
      }
    } catch (FileNotFoundException e) {
      printToFile(filename+Integer.toString(index)+".points",result);
    }
  }
  private void printToFile(String filename,ArrayList<Point> points){
    try {
      PrintStream output = new PrintStream(new FileOutputStream(filename));
      int x,y;
      for (Point p:points) output.println(Integer.toString((int)p.getX())+" "+Integer.toString((int)p.getY()));
      output.close();
    } catch (FileNotFoundException e) {
      System.err.println("I/O exception: unable to create "+filename);
    }
  }

  //FILE LOADER
  private ArrayList<Point> readFromFile(String filename) {
    String line;
    String[] coordinates;
    ArrayList<Point> points=new ArrayList<Point>();
    try {
      BufferedReader input = new BufferedReader(
          new InputStreamReader(new FileInputStream(filename))
          );
      try {
        while ((line=input.readLine())!=null) {
          coordinates=line.split("\\s+");
          points.add(new Point(Integer.parseInt(coordinates[0]),
                Integer.parseInt(coordinates[1])));
        }
      } catch (IOException e) {
        System.err.println("Exception: interrupted I/O.");
      } finally {
        try {
          input.close();
        } catch (IOException e) {
          System.err.println("I/O exception: unable to close "+filename);
        }
      }
    } catch (FileNotFoundException e) {
      System.err.println("Input file not found.");
    }
    return points;
  }
}
