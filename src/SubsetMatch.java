import java.util.HashMap;
import java.util.Map;

class SubsetMatch{
    public String minWindow(String s, String t){
        if(s.length() == 0 || t.length()==0)
                return "";
        
        HashMap<Character,Integer> targetMap = new HashMap<>();
        for(char c: t.toCharArray()){
            targetMap.put(c, targetMap.getOrDefault(c, 0) + 1);
            // System.out.print("target: "+ c + ":"+ targetMap.get(c));
        }

        int res = Integer.MAX_VALUE;
        String substring = "";
        int n = s.length();
        int mini = 0, minj=0;
        int l=0;
        int r = l;
        HashMap<Character,Integer> windowMap = new HashMap<>();
        while( l<n && r<n){
            windowMap.put(s.charAt(r), windowMap.getOrDefault(s.charAt(r), 0)+1);
            System.out.print("string: "+ s.charAt(r) + ":"+ windowMap.get(s.charAt(r)) + "\n");
            if(checkMaps(targetMap, windowMap)){
                res = Math.min(res, r-l);
                mini = l;
                minj= r;
                l +=1;
                
            }else{
                r += 1;
            }
        }

        return res !=0? s.substring(minj+1, mini+1): "";
    }
    boolean checkMaps(HashMap<Character, Integer> map1, HashMap<Character, Integer> map2){
        System.out.print("checking");
        for(Map.Entry<Character, Integer> e : map1.entrySet()){
            if(map2.getOrDefault(e.getKey(), null) == null || e.getValue() > map2.get(e.getKey())){
                System.out.print(map2.get("false:" + e.getKey()));
                return false;
            }
        }
        return true;
    }

    public void main(){
        String s ="TAA";
        String t = "AA";
        System.out.print("Starting code \n");
        System.out.print("\n ans="+minWindow(s, t) +"\n");
    }
}