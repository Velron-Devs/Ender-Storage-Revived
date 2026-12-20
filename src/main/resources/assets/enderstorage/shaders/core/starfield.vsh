#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec2 UV0;

out vec3 fPos;
out float fTime;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    // Position is camera relative and world aligned, the ray from the fragment to the camera is therefore already
    // in "world" orientation (the old shader needed to rotate it back by the players yaw / pitch).
    fPos = Position;
    // The render time (in ticks) is passed in through the first UV channel.
    fTime = UV0.x;
}
