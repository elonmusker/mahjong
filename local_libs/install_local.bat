@echo off
mvn install:install-file -Dfile=./kernel.jar -DgroupId=com.ddm -DartifactId=kernel -Dversion=1.0 -Dpackaging=jar
echo Done.
pause