for i in 1 2 3 4 5; do
  time curl -s -o /dev/null http://localhost:8888/todos &
done
wait
