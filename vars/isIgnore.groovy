def call(Map map) {

    def flag = true

    if (map.containsKey('compile') && map.get('compile') == false) {
        flag = false
    }
    return flag
}