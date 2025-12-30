import re

def verify():
    print("Verifying data.sql...")
    try:
        with open("backend/src/main/resources/data.sql", "r", encoding="utf-8") as f:
            content = f.read()
            
        print(f"File size: {len(content)} chars")
        
        # Check for Arjun
        arjun_matches = re.findall(r'अर्जुन\S*', content)
        print(f"Details containing 'Arjun' (count={len(arjun_matches)}):")
        # Print first few using ascii representation
        print([a.encode('unicode_escape').decode('ascii') for a in arjun_matches[:20]])
        
        # Check for specific known bad cases
        bad_arjun = [m for m in arjun_matches if "को" in m]
        if bad_arjun:
             print(f"FAILED: Found 'ArjunKo' count= {len(bad_arjun)}")
             print([m.encode('unicode_escape').decode('ascii') for m in bad_arjun])
        else:
             print("SUCCESS: No 'ArjunKo' found!")

        # Check for specific cleanings
        # "को" preceded by a char
        ko_matches = re.findall(r'(\S+)(को)\b', content)
        if ko_matches:
            print(f"Found potentially uncleaned 'ko' suffixes: {len(ko_matches)}")
            print([m[0].encode('unicode_escape').decode('ascii') + "+ko" for m in ko_matches[:20]])
        else:
            print("No simple uncleaned 'ko' found!")

        # Check for "ने"
        ne_matches = re.findall(r'(\S+)(ने)\b', content)
        if ne_matches:
             print(f"Found 'ne' suffixes: {len(ne_matches)}")
             print([m[0].encode('unicode_escape').decode('ascii') + "+ne" for m in ne_matches[:20]])
             
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    verify()
