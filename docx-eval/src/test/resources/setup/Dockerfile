FROM debian:latest
RUN apt-get update && apt-get install -y libreoffice default-jre-headless libreoffice-java-common
EXPOSE 8100
CMD soffice --headless --accept="socket,host=0.0.0.0,port=8100;urp;" --nofirststartwizard
