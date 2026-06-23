package cyber;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;
import edu.rutgers.cs112.LL.LLNode;
/*  
 * This class represents a cyber crime investigation.  It contains a directory of hackers, which is a resizing
 * hash table. The hash table is an array of HNode objects, which are linked lists of Hacker objects.  
 * 
 * The class contains methods to add a hacker to the directory, remove a hacker from the directory.
 * You will implement these methods, to create and use the HashTable, as well as analyze the data in the directory.
 * 
 * @author Colin Sullivan
 */
public class CyberCrimeDatabase {
       
    private LLNode<Hacker>[] hackerDatabase;
    private int numHackers = 0; 

    public CyberCrimeDatabase() {
        hackerDatabase = new LLNode[10];
    }

    public void initializeDatabase(String inputFile) { 
        // DO NOT EDIT
        StdIn.setFile(inputFile);  
        while(!StdIn.isEmpty()){
            addHacker(readSingleHacker());
        }
    }

    /**
     * Reads data from the input file for a single incident
     * Create a Hacker object for this Incident
     */
     public Hacker readSingleHacker(){  
        // write your code here
       String name = StdIn.readLine();
       String ipHash = StdIn.readLine();
       String location = StdIn.readLine();
       String OperatingSys = StdIn.readLine();
       String webServer = StdIn.readLine();
       String date = StdIn.readLine();
       String urlHash = StdIn.readLine();

        Incident incident = new Incident(OperatingSys,webServer, date, location, ipHash, urlHash);
    Hacker hacker = new Hacker(name); //creating hacker with given name
    hacker.getIncidents().add(incident);
    return hacker;

    }

    /**
     * Adds a Hacker into the hash table, calls resize() when it is necessary to resize our hash table
     * If the Hacker name already exists, then add all of the toAdd Hacker’s incidents to the existing Hacker object
     * @param toAdd the Hacker to add into the hash table
     */
    public void addHacker(Hacker toAdd) {
        // write your code here
        //empty index case: add hacker 
        //if it is same hacker name, merge the incidents
        //if it is a different hacker, add to the end of LL
        int index = Math.abs(toAdd.hashCode()) % hackerDatabase.length; //hash function used to compute index
        LLNode<Hacker> head = hackerDatabase[index];

        //empty list
        if (head == null) {
            hackerDatabase[index] = new LLNode<Hacker>(toAdd);
            numHackers++;
            if (numHackers >= hackerDatabase.length /2) {
                resize();

            }
            return;
        }
        LLNode<Hacker> current = head;

        //checking if theres a duplicate hacket name
        while (current != null) {
            if (current.getData().getName().equals(toAdd.getName())) {
                current.getData().getIncidents().addAll(toAdd.getIncidents());
                return;
            }
            if (current.getNext() == null) 
                break;
            current = current.getNext();
    }

            //adding to end of lL
            current.setNext(new LLNode<Hacker>(toAdd));
            numHackers++;

            if (numHackers >= hackerDatabase.length /2) {
                resize();



        }
    }

    /**
     * Double the length of our hash table, and reinsert the existing nodes into their new indices 
     * Remember that the current nodes will now have new places in the hash table and need to be reinserted, 
     *  since the hash function depends on the size of the hash table 
     * Called within addHacker
     */
    private void resize() {
        // write your code here
        LLNode<Hacker>[] oldDB = hackerDatabase;

        //table is doubled in size
        hackerDatabase = (LLNode<Hacker>[]) new LLNode[oldDB.length * 2];
        numHackers = 0;

        //reinserting every hacker into table by rehashing

        for (int i = 0; i < oldDB.length; i++) {
            LLNode<Hacker> curr = oldDB[i];
            while (curr != null) {
                addHacker(curr.getData());
                curr = curr.getNext();
            }
        }

    }

    /**
     * Given the name of a Hacker, search for a Hacker in the database
     * Remember that the Hacker can only appear in the index given by the hash function on the assignment description 
     * @param toSearch name of the Hacker to search for
     * @return the Hacker object if found, or null if not found
     */
    public Hacker find(String toSearch) {
        // write your code here
        int index = Math.abs(toSearch.hashCode()) % hackerDatabase.length;
        LLNode<Hacker> curr = hackerDatabase[index];

        while (curr != null) {
            if (curr.getData().getName().equals(toSearch)) {
                return curr.getData();
            }
            curr = curr.getNext();

        }

        return null;



    }

    /**
     * Given the name of a Hacker, delete a Hacker from the database 
     * Once again, use the hash function to your advantage to reduce the search range 
     * @param toDelete name of the Hacker to delete 
     * @return the Hacker object that was just removed, or null if nothing was removed
     */
    public Hacker delete(String toDelete) {
        // write your code here
       //needs to delete head, midle or end of LL
       int index = Math.abs(toDelete.hashCode()) % hackerDatabase.length;

       LLNode<Hacker> curr = hackerDatabase[index];
       LLNode<Hacker> prev = null;

       //traverse list to find hacker 

       while (curr != null) {
        if (curr.getData().getName().equals(toDelete)) {
            if (prev == null) {
                hackerDatabase[index] = curr.getNext();
            }
            else {
                prev.setNext(curr.getNext());
            }

            numHackers--;
            return curr.getData();
            }

            prev = curr; //moving prev and curr forward
            curr = curr.getNext();



        }
        return null;
       }
    

    /**
     * This method attempts to combine two Hackers into one Hacker, if they both exist in the database
     * Combine the hacker with LESS incidents into the one with more incidents
     * @param hacker1 name of the first Hacker 
     * @param hacker2 name of the second Hacker
     * @return true if successfully combined, false if we were unable to combine the Hackers
     */
    public boolean combineHackers(String hacker1, String hacker2) {  
        // write your code here

        Hacker h1 = find(hacker1);
        Hacker h2 = find(hacker2);

        //returns false is neither hacker exists

        if (h1 == null || h2 == null) {
            return false;
        }

        //finding which hacker has more incidents

        Hacker bigger; Hacker smaller;
        if (h1.getIncidents().size() >= h2.getIncidents().size()) {
            bigger = h1;
            smaller = h2;
        }
        else {
            bigger = h2;
            smaller = h1;
        }

        bigger.getIncidents().addAll(smaller.getIncidents());
        bigger.addAlias(smaller.getName());
        delete(smaller.getName());
        return true;

    }

    /**
     * Find the top N most wanted Hackers, using the provided Max PQ class to help
     * The Hacker compareTo() method is used by the Max PQ, comparing number of incidents, and Hacker names for tiebreakers
     * @param n number of Hackers to find (ex: if n is 10 then Top 10 most wanted)
     * @return an ArrayList with the N most wanted Hackers
     */
    public ArrayList<Hacker> getNMostWanted(int n) {
       // write your code here
       ArrayList<Hacker> allHackers = new ArrayList<>();
       MaxPQ<Hacker> pq = new MaxPQ<>();

       //have to insert hackers into pq and extract top n hackers

       for (int i = 0; i < hackerDatabase.length; i++) {
        LLNode<Hacker> curr = hackerDatabase[i];
        

        while (curr != null) {
            pq.insert(curr.getData());
            curr = curr.getNext();
        }
       }
       for (int i = 0; i < n && !pq.isEmpty(); i++) {
        allHackers.add(pq.delMax());
       }


         return allHackers;



    }

    /**
     * Given an OS, find all Hackers who have used this OS and add them to an ArrayList
     * Go through each Hackers incidents, and see if the given OS was used by this Hacker,
     *  if it was, then add this Hacker to the ArrayList. Make sure not to add duplicates. 
     * @param os the OS we are searching for
     * @return an ArrayList of all Hackers which have used this OS 
     */
    public ArrayList<Hacker> getHackersByOS(String os) {
        // write your code here
        ArrayList<Hacker> allHackers = new ArrayList<>();

        //traversing hash tsble and checking each hackers incidents for given os, if found add hacker to arraylist

        for (int i = 0; i < hackerDatabase.length; i++) {
            LLNode<Hacker> curr = hackerDatabase[i];

            while (curr != null) {
                Hacker hacker = curr.getData();


                for (Incident incidents : hacker.getIncidents()) {
                    if (incidents.getOS().equals(os)) {
                        if (!allHackers.contains(hacker)) {
                        allHackers.add(hacker);
                        }
                        break;
                    }
                }
                curr = curr.getNext();
            }
        }
        return allHackers;



    }

    /* ============================================================
     * RISK SCORING & ANALYTICS EXTENSION (added beyond the original
     * assignment requirements)
     *
     * The original assignment ranks "most wanted" hackers purely by
     * incident count. That treats a hacker with 10 incidents against
     * the same server the same as one who has hit 10 different
     * countries using 10 different exploits -- the second is clearly
     * the bigger threat. This extension adds a weighted risk score
     * plus some basic trend/hotspot analytics over the dataset.
     * ============================================================
     */

    // Tunable weights for the risk score formula
    private static final double INCIDENT_WEIGHT = 2.0;
    private static final double OS_DIVERSITY_WEIGHT = 3.0;
    private static final double SERVER_DIVERSITY_WEIGHT = 2.0;
    private static final double COUNTRY_DIVERSITY_WEIGHT = 4.0;
    private static final double MAX_RECENCY_BONUS = 10.0;

    /**
     * Computes a weighted risk score for a single Hacker, based on:
     *  - total number of incidents (raw activity level)
     *  - how many distinct operating systems they've exploited (versatility)
     *  - how many distinct web servers they've targeted (versatility)
     *  - how many distinct countries they've operated in (reach)
     *  - how recently they were last active, relative to the most
     *    recent incident in the entire database (active threats > cold cases)
     *
     * @param hacker the Hacker to score
     * @return a risk score; higher means more dangerous
     */
    public double getRiskScore(Hacker hacker) {
        ArrayList<Incident> incidents = hacker.getIncidents();
        if (incidents == null || incidents.isEmpty()) {
            return 0.0;
        }

        HashSet<String> distinctOS = new HashSet<>();
        HashSet<String> distinctServers = new HashSet<>();
        HashSet<String> distinctCountries = new HashSet<>();
        String mostRecentForHacker = null;

        for (Incident incident : incidents) {
            distinctOS.add(incident.getOS());
            distinctServers.add(incident.getWebServer());
            distinctCountries.add(incident.getLocation());
            if (mostRecentForHacker == null || incident.getDate().compareTo(mostRecentForHacker) > 0) {
                mostRecentForHacker = incident.getDate();
            }
        }

        double activityScore = incidents.size() * INCIDENT_WEIGHT;
        double diversityScore = (distinctOS.size() * OS_DIVERSITY_WEIGHT)
                + (distinctServers.size() * SERVER_DIVERSITY_WEIGHT)
                + (distinctCountries.size() * COUNTRY_DIVERSITY_WEIGHT);
        double recencyScore = computeRecencyBonus(mostRecentForHacker);

        return activityScore + diversityScore + recencyScore;
    }

    /**
     * Recency bonus: hackers whose most recent incident is close to the
     * most recent incident date seen anywhere in the database get a bigger
     * bonus (they're still "active"). Older last-seen dates taper toward 0.
     *
     * @param mostRecentForHacker the most recent incident date for one hacker
     * @return a bonus between 0 and MAX_RECENCY_BONUS
     */
    private double computeRecencyBonus(String mostRecentForHacker) {
        String globalMostRecent = getMostRecentIncidentDate();
        if (globalMostRecent == null || mostRecentForHacker == null) {
            return 0.0;
        }

        int hackerYear = parseYear(mostRecentForHacker);
        int globalYear = parseYear(globalMostRecent);
        if (hackerYear < 0 || globalYear < 0) {
            return 0.0;
        }

        int yearsSinceLastSeen = globalYear - hackerYear;
        double bonus = MAX_RECENCY_BONUS - yearsSinceLastSeen;
        return Math.max(0.0, bonus);
    }

    /**
     * Parses the leading 4-digit year out of a date string formatted as YYYY-MM-DD.
     * Returns -1 if the date can't be parsed, so callers can fail gracefully.
     */
    private int parseYear(String date) {
        try {
            return Integer.parseInt(date.substring(0, 4));
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Scans every incident in the database to find the most recent date on record.
     * Used as the reference point for the recency bonus in getRiskScore().
     *
     * @return the most recent incident date as a String, or null if the database is empty
     */
    private String getMostRecentIncidentDate() {
        String mostRecent = null;
        for (int i = 0; i < hackerDatabase.length; i++) {
            LLNode<Hacker> curr = hackerDatabase[i];
            while (curr != null) {
                if (curr.getData() != null) {
                    for (Incident incident : curr.getData().getIncidents()) {
                        if (mostRecent == null || incident.getDate().compareTo(mostRecent) > 0) {
                            mostRecent = incident.getDate();
                        }
                    }
                }
                curr = curr.getNext();
            }
        }
        return mostRecent;
    }

    /**
     * Find the top N highest-risk Hackers using the weighted risk score
     * (rather than raw incident count, like getNMostWanted does).
     * Uses the same MaxPQ approach as getNMostWanted, but with a custom
     * comparator based on getRiskScore().
     *
     * @param n number of Hackers to return
     * @return an ArrayList of the N highest-risk Hackers, descending by risk score
     */
    public ArrayList<Hacker> getTopRiskHackers(int n) {
        ArrayList<Hacker> riskiestHackers = new ArrayList<>();
        MaxPQ<Hacker> pq = new MaxPQ<>((a, b) -> Double.compare(getRiskScore(a), getRiskScore(b)));

        for (int i = 0; i < hackerDatabase.length; i++) {
            LLNode<Hacker> curr = hackerDatabase[i];
            while (curr != null) {
                if (curr.getData() != null) {
                    pq.insert(curr.getData());
                }
                curr = curr.getNext();
            }
        }

        for (int i = 0; i < n && !pq.isEmpty(); i++) {
            riskiestHackers.add(pq.delMax());
        }
        return riskiestHackers;
    }

    /**
     * Counts incidents per country across the entire database, sorted from
     * most to least incidents. Useful for spotting geographic hotspots.
     *
     * @return a LinkedHashMap of country -> incident count, sorted descending by count
     */
    public Map<String, Integer> getCountryHotspots() {
        HashMap<String, Integer> rawCounts = new HashMap<>();

        for (int i = 0; i < hackerDatabase.length; i++) {
            LLNode<Hacker> curr = hackerDatabase[i];
            while (curr != null) {
                if (curr.getData() != null) {
                    for (Incident incident : curr.getData().getIncidents()) {
                        String country = incident.getLocation();
                        rawCounts.put(country, rawCounts.getOrDefault(country, 0) + 1);
                    }
                }
                curr = curr.getNext();
            }
        }

        return sortByValueDescending(rawCounts);
    }

    /**
     * Counts incidents per year across the entire database. Useful for
     * spotting whether attacks are trending up, down, or clustering
     * around specific years.
     *
     * @return a LinkedHashMap of year -> incident count, sorted ascending by year
     */
    public Map<String, Integer> getIncidentTrendByYear() {
        HashMap<String, Integer> rawCounts = new HashMap<>();

        for (int i = 0; i < hackerDatabase.length; i++) {
            LLNode<Hacker> curr = hackerDatabase[i];
            while (curr != null) {
                if (curr.getData() != null) {
                    for (Incident incident : curr.getData().getIncidents()) {
                        String year = incident.getDate().substring(0, 4);
                        rawCounts.put(year, rawCounts.getOrDefault(year, 0) + 1);
                    }
                }
                curr = curr.getNext();
            }
        }

        // Sort by year ascending (chronological), not by count
        List<String> years = new ArrayList<>(rawCounts.keySet());
        Collections.sort(years);

        LinkedHashMap<String, Integer> sorted = new LinkedHashMap<>();
        for (String year : years) {
            sorted.put(year, rawCounts.get(year));
        }
        return sorted;
    }

    /**
     * Helper that sorts a String->Integer map by value, descending,
     * and returns it as a LinkedHashMap (which preserves insertion order
     * on iteration).
     */
    private Map<String, Integer> sortByValueDescending(HashMap<String, Integer> map) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(map.entrySet());
        Collections.sort(entries, (a, b) -> b.getValue() - a.getValue());

        LinkedHashMap<String, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : entries) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }

    /**
     * PROVIDED--DO NOT MODIFY!
     * Outputs the entire hacker directory to a specified file.
     * @param outputFile The file to write the directory's contents to.
     */
     public void printHackerDirectory() { 
        System.out.println(toString());
    } 

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.hackerDatabase.length; i++) {
            LLNode<Hacker> headHackerNode = hackerDatabase[i];
            while (headHackerNode != null) {
                if (headHackerNode.getData() != null) {
                    sb.append(headHackerNode.getData().toString()).append("\n");
                    ArrayList<Incident> incidents = headHackerNode.getData().getIncidents();
                    for (Incident incident : incidents) {
                        sb.append("\t" +incident.toString()).append("\n");
                    }
                }
                headHackerNode = headHackerNode.getNext();
            } 
        }
        return sb.toString();
    }

    public LLNode<Hacker>[] getHackerDatabase() {
        return hackerDatabase;
    }
}
