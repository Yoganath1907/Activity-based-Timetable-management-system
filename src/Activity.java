
import java.time.LocalDate;
import java.time.LocalTime;

public class Activity {
    private int id;
    private String courseName;
    private String faculty;
    private String room;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String section;
    
    // Constructor
    public Activity(String courseName, String faculty, String room, 
                   LocalDate date, LocalTime startTime, LocalTime endTime, String section) {
        this.courseName = courseName;
        this.faculty = faculty;
        this.room = room;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.section = section;
    }
    
    // Getters and Setters
    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }
    
    public String getCourseName() { 
        return courseName; 
    }
    
    public String getFaculty() { 
        return faculty; 
    }
    
    public String getRoom() { 
        return room; 
    }
    
    public LocalDate getDate() { 
        return date; 
    }
    
    public LocalTime getStartTime() { 
        return startTime; 
    }
    
    public LocalTime getEndTime() { 
        return endTime; 
    }
    
    public String getSection() { 
        return section; 
    }
    
    // Check if this activity conflicts with another activity
    public boolean hasConflict(Activity other) {
        if (!this.date.equals(other.date)) {
            return false;
        }
        return !(this.endTime.isBefore(other.startTime) || 
                this.startTime.isAfter(other.endTime));
    }
    
    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s-%s | %s", 
            courseName, faculty, room, startTime, endTime, section);
    }
}


