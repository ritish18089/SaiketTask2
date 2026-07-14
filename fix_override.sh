sed -i '/@Override/{
N
/    @Override/ s/.*\n/    @Override\n/
}' app/src/main/java/com/example/HomeActivity.java
